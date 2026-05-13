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
  [schema :- MObject]
  (try
    (m/validator schema)
    true
    (catch Exception _error
      false)))

(s/defn schema-closed? :- s/Bool
  "Determines if a Malli map schema is closed (does not allow extra keys) 
   by checking for the :closed option in the schema definition."
  [schema :- MObject]
  (and
   (vector? schema)
   (= :map (first schema))
   (boolean (get (second schema) :closed false))))

(s/defn node-count* :- s/Int
  "Recursively counts the total number of nodes in a Malli schema, 
   including all nested elements."
  [schema :- MObject]
  (cond
    ;; vector schema (most common form)
    (vector? schema)
    (let [[_tag & children] schema]
      (inc (reduce + 0 (map node-count* children))))

    ;; map properties (like {:optional true})
    (map? schema)
    (reduce + 0 (map node-count* (vals schema)))

    ;; seqs (just in case)
    (sequential? schema)
    (reduce + 0 (map node-count* schema))

    ;; leaf node (keywords, symbols, etc.)
    :else
    1))

(s/defn max-depth* :- s/Int
  "Recursively calculates the maximum depth of a Malli schema 
   by traversing all nested elements and keeping track of 
   the current depth level."
  [schema :- MObject]
  (cond
    ;; vector schema
    (vector? schema)
    (let [[_tag & children] schema
          child-depths (map max-depth* children)]
      (if (seq child-depths)
        (inc (apply max child-depths))
        1))

    ;; map (like {:optional true}) — ignore for depth
    (map? schema)
    (let [child-depths (map max-depth* (vals schema))]
      (if (seq child-depths)
        (apply max child-depths)
        0))

    ;; leaf
    :else
    1))

(s/defn collect-nested-maps-count* :- s/Int
  "Recursively counts the number of nested map schemas within 
   a Malli schema by traversing all elements and incrementing 
   the count whenever a map schema is encountered."
  [schema :- MObject]
  (cond
    ;; vector schema
    (vector? schema)
    (let [[first-elem & rest-elems] schema
          count-self (if (= first-elem :map) 1 0)
          ;; recursively count maps in children
          children-count (apply + (map collect-nested-maps-count* rest-elems))]
      (+ count-self children-count))

    ;; map metadata -> ignore
    (map? schema)
    0

    ;; leaf -> no maps here
    :else
    0))

(s/defn collect-required-keys* :- #{s/Symbol}
  "Recursively collects all required keys from a Malli schema 
   by traversing the schema structure and identifying keys that 
   are not marked as optional."
  [schema :- MObject]
  (cond
    ;; only maps define keys
    (and (vector? schema) (= :map (first schema)))
    (let [[_map-tag maybe-props & entries] schema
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
    (vector? schema)
    (apply union (map collect-required-keys* schema))

    (map? schema)
    (apply union (map collect-required-keys* (vals schema)))

    :else
    #{}))

(s/defn collect-optional-keys* :- #{s/Symbol}
  "Recursively collects all optional keys from a Malli schema by 
   traversing the schema structure and identifying keys that are 
   marked with :optional true in their metadata."
  [schema :- MObject]
  (cond
    ;; vector schema
    (vector? schema)
    (let [[k metadata & _rest] schema
          ;; if meta is a map and contains :optional true
          opt? (and (map? metadata) (:optional metadata))
          child-keys (map collect-optional-keys* schema)]
      (apply union
             (cond-> child-keys
               opt? (conj #{k}))))

    ;; map (unlikely here) -> recurse on values
    (map? schema)
    (apply union (map collect-optional-keys* (vals schema)))

    ;; leaves -> nothing
    :else
    #{}))

(s/defn collect-types* :- #{s/Symbol}
  "Recursively collects all unique type keywords from a Malli 
   schema by traversing the schema structure and identifying 
   keywords that represent types."
  [schema :- MObject]
  (cond
    ;; vector schema (map, fields, etc.)
    (vector? schema)
    (apply union (map collect-types* schema))

    ;; map — only recurse if it’s not an option metadata map
    (map? schema)
    (if (every? keyword? (keys schema))
      ;; likely a metadata/options map, ignore values
      #{}
      ;; otherwise recurse normally
      (apply union (map collect-types* (vals schema))))

    ;; ignore functions
    (fn? schema)
    #{}

    ;; leaf node (keyword/symbol/type)
    :else
    #{schema}))

(s/defn collect-leaf-types* :- #{s/Symbol}
  "Recursively collects only the leaf type keywords from a Malli 
   schema by traversing the schema structure and including only 
   keywords that represent types at the leaf level 
   (ignoring keys and structural elements)."
  [schema :- MObject]
  (cond
    ;; vector schema
    (vector? schema)
    (let [[_tag & children] schema]
      (apply union (map collect-leaf-types* children)))

    ;; map metadata (like {:optional true}) -> ignore
    (map? schema)
    #{}

    ;; leaf type -> include only type keywords (ignore keys like :name, structural :map)
    (keyword? schema)
    (if (#{:map} schema)
      #{}
      #{schema})

    ;; anything else -> ignore
    :else
    #{}))

(s/defn collect-type-counts* :- {s/Symbol s/Int}
  "Recursively counts the occurrences of each type keyword in a Malli 
   schema by traversing the schema structure and maintaining a frequency 
   map of types, while ignoring keys and structural elements."
  [schema :- MObject]
  (cond
    ;; vector schema
    (vector? schema)
    (let [[_k maybe-meta maybe-type & _rest] schema
          ;; the actual type node is the last element if it's a leaf type
          type-node (cond
                      (and maybe-type (keyword? maybe-type) (not= maybe-type :map)) maybe-type
                      (and maybe-meta (keyword? maybe-meta) (not= maybe-meta :map)) maybe-meta
                      :else nil)
          counts (if type-node {type-node 1} {})
          ;; recursively process children, skipping the key and optional meta
          child-counts (apply merge-with +
                              (map collect-type-counts*
                                   (filter #(and (vector? %) (keyword? (first %))) schema)))]
      (merge-with + counts child-counts))

    ;; map metadata -> ignore
    (map? schema)
    {}

    ;; leaf -> only count if it’s a true type (ignore keys and :map)
    (keyword? schema)
    (if (#{:map} schema) {} {schema 1})

    :else
    {}))

(s/defn schema-has-fn? :- s/Bool
  "Recursively checks if a Malli schema contains any function nodes 
   by traversing the schema structure and identifying any elements 
   that are functions."
  [schema :- MObject]
  (boolean
   (cond
     (fn? schema) true

     (vector? schema)
     (some schema-has-fn? (rest schema))

     (map? schema)
     (some schema-has-fn? (vals schema))

     :else
     false)))

(s/defn collect-custom-fns* :- #{s/Symbol}
  "Recursively collects all custom function nodes from a Malli schema 
   by traversing the schema structure and identifying any elements that 
   are functions, while ignoring built-in predicates and structural elements."
  [schema :- MObject]
  (cond
    ;; vector schema
    (vector? schema)
    (let [[sym & children] schema]
      (cond
        ;; only collect functions in these contexts
        (#{:fn :and :or} sym)
        (let [fns (filter fn? children)
              nested (map collect-custom-fns* children)]
          (apply union
                 (concat (map hash-set fns)
                         nested)))

        ;; otherwise just recurse
        :else
        (apply union (map collect-custom-fns* children))))

    ;; maps -> recurse values
    (map? schema)
    (apply union (map collect-custom-fns* (vals schema)))

    ;; ignore bare functions (like string?)
    (fn? schema)
    #{}

    :else
    #{}))

(s/defn schema-info :- SInfoMap
  "Generates a comprehensive information map about a given Malli schema, 
   including its validity, structure, keys, types, and behavior by 
   utilizing various helper functions to analyze different aspects of the schema."
  [schema :- MObject]
  {:schema
   {:valid? (schema-valid? schema)
    :closed? (schema-closed? schema)}

   :structure
   {:node-count (node-count* schema)
    :max-depth (max-depth* schema)
    :nested-maps-count (collect-nested-maps-count* schema)}

   :keys
   {:required (collect-required-keys* schema)
    :optional (collect-optional-keys* schema)}

   :types
   {:all (collect-types* schema)
    :leaf (collect-leaf-types* schema)
    :counts (collect-type-counts* schema)}

   :behavior
   {:has-fn? (schema-has-fn? schema)
    :custom-fns (collect-custom-fns* schema)}})
