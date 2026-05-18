(ns schemallic.operator.intersect
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn schema-intersect :- MObject
  "Computes the structural intersection of two Malli map schemas.
   Keeps only keys present in both schemas and recursively intersects nested maps.
   For non-map schemas, returns the first schema."
  [m1 :- MObject
   m2 :- MObject]

  ;; if either isn't a form-like structure, return first
  (if (and (sequential? m1)
           (sequential? m2)
           (= :map (first m1))
           (= :map (first m2)))

    (let [flds1 (into {} (map (fn [[k v]] [k v]) (rest m1)))
          flds2 (into {} (map (fn [[k v]] [k v]) (rest m2)))]
      (into
       [:map]
       (for [[k s1] flds1
             :let [s2 (get flds2 k)]
             :when s2]
         [k (schema-intersect s1 s2)])))

    m1))
