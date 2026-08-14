(ns ^:no-doc schemallic.operator.collect
  "Recursive collectors over Malli schemas for operator.core/malli-info.

   Walks a Malli form to gather required/optional keys, type keywords (all,
   leaf, and per-type counts), and custom function nodes. The * suffix marks
   the fns as internal walkers."
  (:require
   [clojure.set :refer [union]]
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn collect-required-keys* :- #{s/Keyword}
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

    ;; recurse into map values
    (map? m)
    (apply union (map collect-required-keys* (vals m)))

    :else
    #{}))

(s/defn collect-optional-keys* :- #{s/Keyword}
  "Recursively collects all optional keys from a Malli schema by 
   traversing the schema structure and identifying keys that are 
   marked with :optional true in their metadata."
  [m :- MObject]
  (cond
    ;; vector schema -- recurse into children
    (vector? m)
    (let [[map-key metadata & _rest] m
          ;; if meta is a map and contains :optional true
          optional? (and (map? metadata) (:optional metadata))
          node-keys (map collect-optional-keys* m)]
      (apply union
             (cond-> node-keys
               optional? (conj #{map-key}))))

    ;; metadata maps -- recurse on values
    (map? m)
    (apply union (map collect-optional-keys* (vals m)))

    ;; leaf nodes are never optional
    :else
    #{}))

(s/defn collect-all-types* :- #{s/Keyword}
  "Recursively collects all unique type keywords from a Malli 
   schema by traversing the schema structure and identifying 
   keywords that represent types.

   Notes: Maps with all-keyword keys (like {:optional true}) are treated as
   metadata and ignored. Real map schemas have non-keyword values."
  [m :- MObject]
  (cond
    ;; vector schema (map, fields, etc.) -- recurse into children
    (vector? m)
    (apply union (map collect-all-types* m))

    ;; map -- only recurse if it's not an option metadata map
    (map? m)
    (if (every? keyword? (keys m))
      #{}
      (apply union (map collect-all-types* (vals m))))

    ;; ignore functions
    (fn? m)
    #{}

    ;; leaf node (keyword/symbol/type)
    :else
    (if (nil? m) #{} #{m})))

(s/defn collect-leaf-types* :- #{s/Keyword}
  "Recursively collects only the leaf type keywords from a Malli 
   schema by traversing the schema structure and including only 
   keywords that represent types at the leaf level 
   (ignoring keys and structural elements)."
  [m :- MObject]
  (cond
    ;; vector schema -- skip leading tag, recurse on children
    (vector? m)
    (let [[_map-tag & nodes] m]
      (apply union (map collect-leaf-types* nodes)))

    ;; metadata maps (like {:optional true}) -- not types, skip
    (map? m)
    #{}

    ;; type keyword -- count it unless it's the structural :map tag
    (keyword? m)
    (if (#{:map} m)
      #{}
      #{m})

    ;; everything else (nil, fn, etc.) -- skip
    :else
    #{}))

(s/defn collect-type-counts* :- {s/Keyword s/Int}
  "Recursively counts the occurrences of each type keyword in a Malli 
   schema by traversing the schema structure and maintaining a frequency 
   map of types, while ignoring keys and structural elements."
  [m :- MObject]
  (cond
    ;; vector schema: skip leading tag, count type keywords in children
    (vector? m)
    (let [[_tag & nodes] m]
      (apply merge-with + (map collect-type-counts* nodes)))

    ;; metadata maps are not types, skip
    (map? m)
    {}

    ;; count this keyword only if it's a real type, not a structural tag like :map
    (keyword? m)
    (if (#{:map} m) {} {m 1})

    :else
    {}))

(s/defn collect-custom-fns* :- #{(s/pred fn?)}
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

    ;; metadata maps -- recurse on values to find fns inside
    (map? m)
    (apply union (map collect-custom-fns* (vals m)))

    ;; ignore bare functions (like string?)
    (fn? m)
    #{}

    :else
    #{}))
