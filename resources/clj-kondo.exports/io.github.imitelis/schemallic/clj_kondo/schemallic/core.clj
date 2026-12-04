(ns clj-kondo.schemallic.core
  "clj-kondo hooks for schemallic.core macros.

   These hooks teach clj-kondo how to understand schemallic's schema macros:
   - s/def: strip type annotations and docstrings, keep value
   - s/defn: strip type annotations, preserve docstring and return type as metadata
   - s/=>: expand to show the Malli schema form it produces

   Registered in .clj-kondo/config.edn under :hooks :analyze-call"
  (:require [clj-kondo.hooks-api :as api]))

;; Utility predicates
(defn- meaningful?
  "True if node carries semantic meaning (not whitespace/comma/newline)."
  [node]
  (not (contains? #{:whitespace :newline :comma} (api/tag node))))

(defn- schema-separator?
  "True if node is the schema separator symbol ':-'."
  [node]
  (try (= :- (api/sexpr node))
       (catch Exception _ false)))

(defn- schema-primitive?
  "True if node is a schema.core primitive type token (:int, :str, :num, etc.)."
  [node]
  (and (= :token (api/tag node))
       (contains? #{:int :str :num :bool :keyword :symbol :uuid :inst :any}
                  (api/sexpr node))))

;; AST transformation helpers
(defn- strip-schema-args
  "Remove schema annotations (:- Type) from an argument vector node.

   Returns [stripped-args schema-nodes].

   Input:  [x :- s/Int y :- s/Str]
   Output: [[x y] [s/Int s/Str]]"
  [args-node]
  (when args-node
    (let [children (filter meaningful? (:children args-node))
          [stripped schemas]
          (loop [nodes children result [] schemas []]
            (cond
              (empty? nodes) [result schemas]
              (schema-separator? (first nodes))
              (recur (drop 2 nodes) result
                     (if-let [schema (second nodes)]
                       (conj schemas schema)
                       schemas))
              :else
              (recur (rest nodes) (conj result (first nodes)) schemas)))]
      [(api/vector-node stripped) schemas])))
 
 (defn- strip-first-args-from-arity
   "Strip schema args (: - Type) or :as binding only from the first child of an arity list,
    leaving other children untouched.

   Returns [new-arity schema-nodes]."
  [list-node]
  (let [children (:children list-node)
        first-child (first children)]
    (cond
      (= :vector (api/tag first-child))
      [(api/vector-node (strip-schema-args first-child)) []]
      (= :map (api/tag first-child))
      [(api/map-node (strip-as-binding first-child)) []]
      :else [first-child []])))

(defn- strip-arity-node
  "Process a single arity node (vector or map destructuring) by stripping
   schema annotations and :as bindings from its first child only.

   Returns [stripped-arity schema-nodes]."
  [list-node]
  (let [processed (strip-first-args-from-arity list-node)]
    processed))

(defn- strip-as-binding
  "Remove :as bindings from map destructuring to avoid 'unused binding' warnings.

   Input:  {:keys [a b] :as m}
   Output: {:keys [a b]}"
  [node]
  (if (= :map (api/tag node))
    (let [children (:children node)
          filtered (loop [nodes children result []]
                     (cond
                       (empty? nodes) result
                       ;; :as <sym> — skip both the :as token and the symbol
                       (and (= :token (api/tag (first nodes)))
                            (= :as (api/sexpr (first nodes)))
                            (second nodes))
                       (recur (drop 2 nodes) result)
                       :else
                       (recur (rest nodes) (conj result (first nodes)))))]
      (api/map-node filtered))
    node))

(defn- strip-arity-node
  "Process a single arity node (vector or map destructuring) by stripping
   schema annotations and :as bindings from its children.

   Returns [stripped-arity schema-nodes]."
  [list-node]
  (let [processed (map (fn [n]
                         (cond
                           (= :vector (api/tag n))
                           (strip-schema-args n)
                           (= :map (api/tag n))
                           [(strip-as-binding n) []]
                           :else [n []]))
                       (:children list-node))]
    [(api/list-node (map first processed))
     (mapcat second processed)]))

;; s/def hook
(defn def-hook
  "Handle (s/def name ...) forms for clj-kondo.

   Strips:
   - Optional docstring (string after name)
   - Schema type annotation (:- Type)

   Transforms:
   (s/def User {:id s/Int :name s/Str})
   (s/def username :- s/Str \"john\")
   (s/def config \"A config\" :- {:port s/Int} {:port 3000})

   Into plain def forms that clj-kondo understands."
  [{:keys [node]}]
  (let [[_ var-name & rest-args] (:children node)
        meaningful-rest (filter meaningful? rest-args)
        ;; Strip optional docstring (string after var-name)
        meaningful-rest (if (= :token (api/tag (first meaningful-rest)))
                          (let [v (api/sexpr (first meaningful-rest))]
                            (if (string? v) (rest meaningful-rest) meaningful-rest))
                          meaningful-rest)
        ;; Keep schema type annotation analyzable, but strip it from def syntax.
        [type-node meaningful-rest] (if (schema-separator? (first meaningful-rest))
                                      [(second meaningful-rest) (drop 2 meaningful-rest)]
                                      [nil meaningful-rest])
        value-node (first meaningful-rest)
        def-node (api/list-node
                  (list (api/token-node 'def)
                        var-name
                        value-node))
        new-node (if type-node
                   (api/list-node [(api/token-node 'do) type-node def-node])
                   def-node)]
    {:node new-node}))

;; s/=> hook (function schema macro)
(defn- build-malli-fn-schema
  "Build a Malli [:-> ...] schema from return type and arg types.

   Converts schema.core primitives to Malli keywords:
   :int -> :int, :str -> :string, :num -> :number, :bool -> :boolean, etc.

   Non-primitive types (s/Any, custom schemas) are passed through as-is."
  [return-type arg-types]
  (let [type-map {:int :int :str :string :num :number :bool :boolean
                  :keyword :keyword :symbol :symbol :uuid :uuid :inst :inst :any :any}
        convert (fn [t]
                  (if (schema-primitive? t)
                    (type-map (api/sexpr t))
                    (api/sexpr t)))]
    (into [:->]
          (concat (map convert arg-types)
                  [(convert return-type)]))))

(defn- parse-fn-schema-args
  "Parse s/=> macro arguments into a structured map.

   Single arity:  (=> Ret Arg1 Arg2 ...)  ->  {:kind :single-arity :return-type Ret :arg-types [Arg1 Arg2 ...]}
   Multi-arity:   (=> (=> Ret1 Arg1) (=> Ret2 Arg2 Arg3))
                 -> {:kind :multi-arity :arities [{:return-type Ret1 :arg-types [Arg1]}
                                                 {:return-type Ret2 :arg-types [Arg2 Arg3]}]}"
  [args]
  (let [meaningful (filter meaningful? args)]
    (if (and (seq meaningful)
             (= :list (api/tag (first meaningful))))
      ;; Multi-arity: each argument is a list (=> Ret Arg...)
      {:kind :multi-arity
       :arities (mapv (fn [arity-list]
                        (let [children (filter meaningful? (:children arity-list))
                              [_ ret & arg-types] children]
                          {:return-type ret :arg-types arg-types}))
                      meaningful)}
      ;; Single arity: first element is return type, rest are arg types
      (let [[ret & arg-types] meaningful]
        {:kind :single-arity :return-type ret :arg-types arg-types}))))

(defn =>-hook
  "Expand s/=> to show the Malli schema form it produces.

   This lets clj-kondo (and IDEs) understand what schema s/=> generates:
   - (s/=> s/Int s/Int s/Int)           -> [:-> :int :int :int]
   - (s/=> (=> s/Str s/Str) ...)        -> [:function [:-> :string :string] ...]

   Called during :analyze-call phase via config.edn."
  [{:keys [node]}]
  (let [[_ & args] (:children node)
        parsed (parse-fn-schema-args args)
        malli-form (cond
                     (= :single-arity (:kind parsed))
                     (build-malli-fn-schema (:return-type parsed) (:arg-types parsed))
                     (= :multi-arity (:kind parsed))
                     (into [:function]
                           (map (fn [a] (build-malli-fn-schema (:return-type a) (:arg-types a)))
                                (:arities parsed))))]
    {:node (api/list-node malli-form)}))

;; s/defn hook
(defn defn-hook
  "Handle (s/defn name ...) forms for clj-kondo.

   Preserves:
   - Docstring (if present)

   Strips:
   - Return type annotation on fn name (name :- ReturnType)
   - Arg type annotations in arg vectors (x :- s/Int)
   - :as bindings in destructuring (to avoid 'unused binding' warnings)

   Transforms:
   (s/defn add \"doc\" :- s/Int [x :- s/Int y :- s/Int] (+ x y))
   (s/defn greet :- s/Str [name :- s/Str] (str \"Hello \" name))

   Into plain defn forms that clj-kondo understands."
  [{:keys [node]}]
  (let [[_ fn-name & rest-args] (:children node)
        meaningful-rest (vec (filter meaningful? rest-args))
        ;; Extract optional docstring (first string after fn name)
        [docstring rest-after-doc] (if (and (not (empty? meaningful-rest))
                                            (= :token (api/tag (first meaningful-rest)))
                                            (string? (api/sexpr (first meaningful-rest))))
                                     [(api/sexpr (first meaningful-rest)) (rest meaningful-rest)]
                                     [nil meaningful-rest])
        ;; Keep return type analyzable, but strip it from defn syntax.
        [ret-type body-rest] (if (schema-separator? (first rest-after-doc))
                               [(second rest-after-doc) (vec (filter meaningful? (drop 2 rest-after-doc)))]
                               [nil (vec (filter meaningful? rest-after-doc))])
        processed-rest (mapv (fn [n]
                               (cond
                                 (= :vector (api/tag n))
                                 (strip-schema-args n)
                                 (= :list (api/tag n))
                                 (strip-arity-node n)
                                 :else [n []]))
                             body-rest)
        new-rest (mapv first processed-rest)
        arg-schemas (mapcat second processed-rest)
        schemas (into (if ret-type [ret-type] []) arg-schemas)
        ;; Build node: (do RetType ArgSchemas... (defn name "docstring"? [args] body...))
        defn-node (api/list-node (concat [(api/token-node 'defn) fn-name]
                                         (when docstring [(api/token-node docstring)])
                                         new-rest))
        new-node (if (seq schemas)
                   (api/list-node (concat [(api/token-node 'do)] schemas [defn-node]))
                   defn-node)]
    {:node new-node}))
