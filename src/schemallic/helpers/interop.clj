(ns schemallic.helpers.interop
  (:require
   [schema.core :as s])
  (:import
   [schema.core Schema]))

(s/defn contains-schema-or-fn? [x]
  "Check if value contains functions, classes, or Schema instances
   Used to determine if collections are pure literals vs mixed with schemas"
  (or (fn? x) (class? x) (instance? Schema x)))

(s/defn pure-literal-vector? [v]
  "Check if vector contains only literal values (no schemas/functions)
   Returns true if vector has no schemas, functions, or classes"
  (and (vector? v)
       (every? #(not (contains-schema-or-fn? %)) v)))

(s/defn pure-literal-set? [v]
  "Check if set contains only literal values (no schemas/functions)
   Returns true if set has no schemas, functions, or classes"
  (and (set? v)
       (every? #(not (contains-schema-or-fn? %)) v)))

(s/defn pure-literal-map? [v]
  "Check if map contains only literal keys and values (no schemas/functions)
   Returns true if both keys and values are free of schemas, functions, or classes"
  (and (map? v)
       (every? (fn [[k v]]
                 (and (not (contains-schema-or-fn? k))
                      (not (contains-schema-or-fn? v)))) v)))
