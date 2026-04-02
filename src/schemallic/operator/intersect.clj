(ns schemallic.operator.intersect
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn schema-intersect :- MObject
  "Computes the structural intersection of two Malli map schemas.
   Keeps only keys present in both schemas and recursively intersects nested maps.
   For non-map schemas, returns the first schema."
  [malli-1 :- MObject
   malli-2 :- MObject]

  ;; if either isn't a form-like structure, return first
  (if (and (sequential? malli-1)
           (sequential? malli-2)
           (= :map (first malli-1))
           (= :map (first malli-2)))

    (let [entries-1 (into {} (map (fn [[k v]] [k v]) (rest malli-1)))
          entries-2 (into {} (map (fn [[k v]] [k v]) (rest malli-2)))]
      (into
       [:map]
       (for [[k schema-1] entries-1
             :let [schema-2 (get entries-2 k)]
             :when schema-2]
         [k (schema-intersect schema-1 schema-2)])))

    malli-1))
