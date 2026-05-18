(ns schemallic.operator.info
  (:require
   [clojure.set :refer [union]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SInfoMap]]))

(s/defn schema-valid? :- s/Bool
  "Checks if the given schema is a valid Malli schema by attempting 
   to create a validator."
  [s :- MObject]
  (try
    (m/validator s)
    true
    (catch Exception _err
      false)))

(s/defn schema-closed? :- s/Bool
  "Determines if a Malli map schema is closed (does not allow extra keys) 
   by checking for the :closed option in the schema definition."
  [s :- MObject]
  (and
   (vector? s)
   (= :map (first s))
   (boolean (get (second s) :closed false))))

(s/defn node-count* :- s/Int
  "Recursively counts the total number of nodes in a Malli schema, 
   including all nested elements."
  [s :- MObject]
  (cond
    ;; vector schema (most common form)
    (vector? s)
    (let [[_tag & nodes] s]
      (inc (reduce + 0 (map node-count* nodes))))

    ;; map properties (like {:optional true})
    (map? s)
    (reduce + 0 (map node-count* (vals s)))

    ;; seqs (just in case)
    (sequential? s)
    (reduce + 0 (map node-count* s))

    ;; leaf node (keywords, symbols, etc.)
    :else
    1))

(s/defn max-depth* :- s/Int
  "Recursively calculates the maximum depth of a Malli schema 
   by traversing all nested elements and keeping track of 
   the current depth level."
  [s :- MObject]
  (cond
    ;; vector schema
    (vector? s)
    (let [[_tag & nodes] s
          node-depths (map max-depth* nodes)]
      (if (seq node-depths)
        (inc (apply max node-depths))
        1))

    ;; map (like {:optional true}) — ignore for depth
    (map? s)
    (let [node-depths (map max-depth* (vals s))]
      (if (seq node-depths)
        (apply max node-depths)
        0))

    ;; leaf
    :else
    1))

(s/defn collect-nested-maps-count* :- s/Int
  "Recursively counts the number of nested map schemas within 
   a Malli schema by traversing all elements and incrementing 
   the count whenever a map schema is encountered."
  [s :- MObject]
  (cond
    ;; vector schema
    (vector? s)
    (let [[first-elem & rest-elems] s
          count-self (if (= first-elem :map) 1 0)
          ;; recursively count maps in nodes
          nodes-count (apply + (map collect-nested-maps-count* rest-elems))]
      (+ count-self nodes-count))

    ;; map metadata -> ignore
    (map? s)
    0

    ;; leaf -> no maps here
    :else
    0))

(s/defn collect-required-keys* :- #{s/Symbol}
  "Recursively collects all required keys from a Malli schema 
   by traversing the schema structure and identifying keys that 
   are not marked as optional."
  [s :- MObject]
  (cond
    ;; only maps define keys
    (and (vector? s) (= :map (first s)))
    (let [[_map-tag maybe-props & ents] s
          ents (if (map? maybe-props) ents (cons maybe-props ents))]
      (reduce
       (fn [acc entry]
         (let [[k metadata] entry
               required? (not (and (map? metadata) (:optional metadata)))]
           (cond-> acc
             required? (conj k)
             true (union (collect-required-keys* entry)))))
       #{}
       ents))

    ;; recurse other vectors (but don't treat them as keys)
    (vector? s)
    (apply union (map collect-required-keys* s))

    (map? s)
    (apply union (map collect-required-keys* (vals s)))

    :else
    #{}))

(s/defn collect-optional-keys* :- #{s/Symbol}
  "Recursively collects all optional keys from a Malli schema by 
   traversing the schema structure and identifying keys that are 
   marked with :optional true in their metadata."
  [s :- MObject]
  (cond
    ;; vector schema
    (vector? s)
    (let [[k metadata & _rest] s
          ;; if meta is a map and contains :optional true
          optional? (and (map? metadata) (:optional metadata))
          node-keys (map collect-optional-keys* s)]
      (apply union
             (cond-> node-keys
               optional? (conj #{k}))))

    ;; map (unlikely here) -> recurse on values
    (map? s)
    (apply union (map collect-optional-keys* (vals s)))

    ;; leaves -> nothing
    :else
    #{}))

(s/defn collect-types* :- #{s/Symbol}
  "Recursively collects all unique type keywords from a Malli 
   schema by traversing the schema structure and identifying 
   keywords that represent types."
  [s :- MObject]
  (cond
    ;; vector schema (map, fields, etc.)
    (vector? s)
    (apply union (map collect-types* s))

    ;; map — only recurse if it’s not an option metadata map
    (map? s)
    (if (every? keyword? (keys s))
      ;; likely a metadata/options map, ignore values
      #{}
      ;; otherwise recurse normally
      (apply union (map collect-types* (vals s))))

    ;; ignore functions
    (fn? s)
    #{}

    ;; leaf node (keyword/symbol/type)
    :else
    #{s}))

(s/defn collect-leaf-types* :- #{s/Symbol}
  "Recursively collects only the leaf type keywords from a Malli 
   schema by traversing the schema structure and including only 
   keywords that represent types at the leaf level 
   (ignoring keys and structural elements)."
  [s :- MObject]
  (cond
    ;; vector schema
    (vector? s)
    (let [[_tag & nodes] s]
      (apply union (map collect-leaf-types* nodes)))

    ;; map metadata (like {:optional true}) -> ignore
    (map? s)
    #{}

    ;; leaf type -> include only type keywords (ignore keys like :name, structural :map)
    (keyword? s)
    (if (#{:map} s)
      #{}
      #{s})

    ;; anything else -> ignore
    :else
    #{}))

(s/defn collect-type-counts* :- {s/Symbol s/Int}
  "Recursively counts the occurrences of each type keyword in a Malli 
   schema by traversing the schema structure and maintaining a frequency 
   map of types, while ignoring keys and structural elements."
  [s :- MObject]
  (cond
    ;; vector schema
    (vector? s)
    (let [[_k maybe-meta maybe-type & _rest] s
          ;; the actual type node is the last element if it's a leaf type
          type-node (cond
                      (and maybe-type (keyword? maybe-type) (not= maybe-type :map)) maybe-type
                      (and maybe-meta (keyword? maybe-meta) (not= maybe-meta :map)) maybe-meta
                      :else nil)
          counts (if type-node {type-node 1} {})
          ;; recursively process nodes, skipping the key and optional meta
          node-counts (apply merge-with +
                             (map collect-type-counts*
                                  (filter #(and (vector? %) (keyword? (first %))) s)))]
      (merge-with + counts node-counts))

    ;; map metadata -> ignore
    (map? s)
    {}

    ;; leaf -> only count if it’s a true type (ignore keys and :map)
    (keyword? s)
    (if (#{:map} s) {} {s 1})

    :else
    {}))

(s/defn schema-has-fn? :- s/Bool
  "Recursively checks if a Malli schema contains any function nodes 
   by traversing the schema structure and identifying any elements 
   that are functions."
  [s :- MObject]
  (boolean
   (cond
     (fn? s) true

     (vector? s)
     (some schema-has-fn? (rest s))

     (map? s)
     (some schema-has-fn? (vals s))

     :else
     false)))

(s/defn collect-custom-fns* :- #{s/Symbol}
  "Recursively collects all custom function nodes from a Malli schema 
   by traversing the schema structure and identifying any elements that 
   are functions, while ignoring built-in predicates and structural elements."
  [s :- MObject]
  (cond
    ;; vector schema
    (vector? s)
    (let [[sym & nodes] s]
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
    (map? s)
    (apply union (map collect-custom-fns* (vals s)))

    ;; ignore bare functions (like string?)
    (fn? s)
    #{}

    :else
    #{}))

(s/defn schema-info :- SInfoMap
  "Generates a comprehensive information map about a given Malli schema, 
   including its validity, structure, keys, types, and behavior by 
   utilizing various helper functions to analyze different aspects of the schema."
  [s :- MObject]
  {:schema
   {:valid? (schema-valid? s)
    :closed? (schema-closed? s)}

   :structure
   {:node-count (node-count* s)
    :max-depth (max-depth* s)
    :nested-maps-count (collect-nested-maps-count* s)}

   :keys
   {:required (collect-required-keys* s)
    :optional (collect-optional-keys* s)}

   :types
   {:all (collect-types* s)
    :leaf (collect-leaf-types* s)
    :counts (collect-type-counts* s)}

   :behavior
   {:has-fn? (schema-has-fn? s)
    :custom-fns (collect-custom-fns* s)}})
