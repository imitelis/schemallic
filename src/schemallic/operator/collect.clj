(ns schemallic.operator.collect
  (:require
   [clojure.set :refer [union]]
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn collect-required-keys* :- #{s/Symbol}
  "Recursively collects all required keys from a Malli schema 
   by traversing the schema structure and identifying keys that 
   are not marked as optional."
  [m :- MObject]
  (cond
    ;; only maps define keys
    (and (vector? m) (= :map (first m)))
    (let [[_map-tag maybe-props & entries] m
          entries (if (map? maybe-props) entries (cons maybe-props entries))]
      (reduce
       (fn [acc entry]
         (let [[k metadata] entry
               required? (not (and (map? metadata) (:optional metadata)))]
           (cond-> acc
             required? (conj k)
             true (union (collect-required-keys* entry)))))
       #{}
       entries))

    ;; recurse other vectors (but don't treat them as keys)
    (vector? m)
    (apply union (map collect-required-keys* m))

    (map? m)
    (apply union (map collect-required-keys* (vals m)))

    :else
    #{}))

(s/defn collect-optional-keys* :- #{s/Symbol}
  "Recursively collects all optional keys from a Malli schema by 
   traversing the schema structure and identifying keys that are 
   marked with :optional true in their metadata."
  [m :- MObject]
  (cond
    ;; vector schema
    (vector? m)
    (let [[map-key metadata & _rest] m
          ;; if meta is a map and contains :optional true
          optional? (and (map? metadata) (:optional metadata))
          node-keys (map collect-optional-keys* m)]
      (apply union
             (cond-> node-keys
               optional? (conj #{map-key}))))

    ;; map (unlikely here) -> recurse on values
    (map? m)
    (apply union (map collect-optional-keys* (vals m)))

    ;; leaves -> nothing
    :else
    #{}))

(s/defn collect-all-types* :- #{s/Symbol}
  "Recursively collects all unique type keywords from a Malli 
   schema by traversing the schema structure and identifying 
   keywords that represent types."
  [m :- MObject]
  (cond
    ;; vector schema (map, fields, etc.)
    (vector? m)
    (apply union (map collect-all-types* m))

    ;; map — only recurse if it’s not an option metadata map
    (map? m)
    (if (every? keyword? (keys m))
      ;; likely a metadata/options map, ignore values
      #{}
      ;; otherwise recurse normally
      (apply union (map collect-all-types* (vals m))))

    ;; ignore functions
    (fn? m)
    #{}

    ;; leaf node (keyword/symbol/type)
    :else
    (if (nil? m) #{} #{m})))

(s/defn collect-leaf-types* :- #{s/Symbol}
  "Recursively collects only the leaf type keywords from a Malli 
   schema by traversing the schema structure and including only 
   keywords that represent types at the leaf level 
   (ignoring keys and structural elements)."
  [m :- MObject]
  (cond
    ;; vector schema
    (vector? m)
    (let [[_map-tag & nodes] m]
      (apply union (map collect-leaf-types* nodes)))

    ;; map metadata (like {:optional true}) -> ignore
    (map? m)
    #{}

    ;; leaf type -> include only type keywords (ignore keys like :name, structural :map)
    (keyword? m)
    (if (#{:map} m)
      #{}
      #{m})

    ;; anything else -> ignore
    :else
    #{}))

(s/defn collect-type-counts* :- {s/Symbol s/Int}
  "Recursively counts the occurrences of each type keyword in a Malli 
   schema by traversing the schema structure and maintaining a frequency 
   map of types, while ignoring keys and structural elements."
  [m :- MObject]
  (cond
    ;; vector schema
    (vector? m)
    (let [[_map-key maybe-meta maybe-type & _rest] m
          ;; the actual type node is the last element if it's a leaf type
          type-node (cond
                      (and maybe-type (keyword? maybe-type) (not= maybe-type :map)) maybe-type
                      (and maybe-meta (keyword? maybe-meta) (not= maybe-meta :map)) maybe-meta
                      :else nil)
          counts (if type-node {type-node 1} {})
          ;; recursively process nodes, skipping the key and optional meta
          node-counts (apply merge-with +
                             (map collect-type-counts*
                                  (filter #(and (vector? %) (keyword? (first %))) m)))]
      (merge-with + counts node-counts))

    ;; map metadata -> ignore
    (map? m)
    {}

    ;; leaf -> only count if it’s a true type (ignore keys and :map)
    (keyword? m)
    (if (#{:map} m) {} {m 1})

    :else
    {}))

(s/defn collect-custom-fns* :- #{s/Symbol}
  "Recursively collects all custom function nodes from a Malli schema 
   by traversing the schema structure and identifying any elements that 
   are functions, while ignoring built-in predicates and structural elements."
  [m :- MObject]
  (cond
    ;; vector schema
    (vector? m)
    (let [[sym & nodes] m]
      (cond
        ;; only collect functions in these contexts
        (#{:fn :and :or} sym)
        (let [fns (filter fn? nodes)
              nested (map collect-custom-fns* nodes)]
          (apply union
                 (concat (map hash-set fns)
                         nested)))

        ;; otherwise just recurse
        :else
        (apply union (map collect-custom-fns* nodes))))

    ;; maps -> recurse values
    (map? m)
    (apply union (map collect-custom-fns* (vals m)))

    ;; ignore bare functions (like string?)
    (fn? m)
    #{}

    :else
    #{}))
