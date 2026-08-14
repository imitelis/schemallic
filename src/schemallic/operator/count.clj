(ns ^:no-doc schemallic.operator.count
  "Structural counters over Malli schemas for operator.core/malli-info.

   Recursively walks a Malli form to compute total nodes, max depth, and
   nested-map count. The * suffix marks the fns as internal walkers."
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn count-total-nodes* :- s/Int
  "Recursively counts the total number of nodes in a Malli schema, 
   including all nested elements."
  [m :- MObject]
  (cond
    ;; vector schema (most common form)
    (vector? m)
    (let [[_tag & nodes] m]
      (inc (reduce + 0 (map count-total-nodes* nodes))))

    ;; map properties (like {:optional true})
    (map? m)
    (reduce + 0 (map count-total-nodes* (vals m)))

    ;; seqs (just in case)
    (sequential? m)
    (reduce + 0 (map count-total-nodes* m))

    ;; leaf node (keywords, symbols, etc.)
    :else
    1))

(s/defn count-max-depth* :- s/Int
  "Recursively calculates the maximum depth of a Malli schema 
   by traversing all nested elements and keeping track of 
   the current depth level."
  [m :- MObject]
  (cond
    ;; vector schema
    (vector? m)
    (let [[_tag & nodes] m
          node-depths (map count-max-depth* nodes)]
      (if (seq node-depths)
        (inc (apply max node-depths))
        1))

    ;; map (like {:optional true}) -- ignore for depth
    (map? m)
    (let [node-depths (map count-max-depth* (vals m))]
      (if (seq node-depths)
        (apply max node-depths)
        0))

    ;; leaf
    :else
    1))

(s/defn count-nested-maps* :- s/Int
  "Recursively counts the number of nested map schemas within 
   a Malli schema by traversing all elements and incrementing 
   the count whenever a map schema is encountered."
  [m :- MObject]
  (cond
    ;; vector schema
    (vector? m)
    (let [[first-elem & rest-elems] m
          count-self (if (= first-elem :map) 1 0)
          ;; recursively count maps in nodes
          nodes-count (apply + (map count-nested-maps* rest-elems))]
      (+ count-self nodes-count))

    ;; metadata maps contribute zero nests
    (map? m)
    0

    ;; leaf nodes are never map schemas
    :else
    0))
