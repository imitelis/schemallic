(ns schemallic.helpers.defn-macro
  (:require [schemallic.converter.core :refer [schema->malli]]
            [schemallic.interop.malli :refer [unwrap-primitives]]))

(defn parse-args
  "Parse typed arguments from vector like [x :- s/Int y :- s/Str]"
  [arg-vec]
  (loop [remaining arg-vec
         specs []]
    (if (< (count remaining) 3)
      specs
      (let [[name arrow type & rest] remaining]
        (if (= arrow :-)
          (recur rest (conj specs {:name name :type type}))
          (recur (drop 1 remaining) specs))))))

(defn is-malli-schema?
  "Detect if a symbol is a Malli schema."
  [sym]
  (and (symbol? sym)
       (or (.startsWith (str sym) "m/")
           (.contains (str sym) "malli"))))

(defn convert-to-malli
  "Convert a schema type to Malli schema if necessary."
  [schema-type]
  (if (is-malli-schema? schema-type)
    schema-type
    `(-> ~schema-type schema->malli unwrap-primitives)))