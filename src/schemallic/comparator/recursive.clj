(ns schemallic.comparator.recursive
  (:require
   [schema.core :as s]
   [schemallic.comparator.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MDebugFn MEqualFn MObject]]))

(s/defn regex-schema-equal? :- s/Bool
  "Compares two regex schemas by comparing their pattern parts"
  [m1  :- MObject
   m2  :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [result (equal-fn (second m1) (second m2) (inc depth))]
    (if result
      true
      (debug-mismatch debug-fn "Regex schema mismatch:" m1 m2))))

(s/defn vector-equal? :- s/Bool
  "Compares two vectors element-wise with recursive equality checking"
  [m1  :- MObject
   m2  :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [result (and (= (count m1) (count m2))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) m1 m2)))]
    (if result
      true
      (debug-mismatch debug-fn "Vector mismatch:" m1 m2))))

(s/defn collection-equal? :- s/Bool
  "Compares two collections element-wise with recursive equality checking"
  [m1  :- MObject
   m2  :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [result (and (= (count m1) (count m2))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) m1 m2)))]
    (if result
      true
      (debug-mismatch debug-fn "Coll mismatch:" m1 m2))))

(s/defn map-fields-equal? :- s/Bool
  "Compares map field collections: keys must match exactly; shared fields compared via equal-fn"
  [m1       :- MObject
   m2       :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [keys1 (map first m1)
        keys2 (map first m2)]
    (cond
      (not= (set keys1) (set keys2))
      (debug-mismatch debug-fn "Different map keys:" (set keys1) (set keys2))

      :else
      (every? (fn [k]
                (let [flds1 (last (first (filter #(= (first %) k) m1)))
                      flds2 (last (first (filter #(= (first %) k) m2)))]
                  (if (equal-fn flds1 flds2 (inc depth))
                    true
                    (debug-mismatch debug-fn "Mismatch at key:" k))))
              keys1))))

(s/defn map-schema-equal? :- s/Bool
  "Compares two map schemas by extracting and comparing their field definitions.
   Handles optional map properties (e.g. {:closed true}) as the second element."
  [m1  :- MObject
   m2  :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [opts1 (when (map? (second m1)) (second m1))
        opts2 (when (map? (second m2)) (second m2))
        flds1 (if opts1 (drop 2 m1) (rest m1))
        flds2 (if opts2 (drop 2 m2) (rest m2))]
    (and (if (and opts1 opts2) (equal-fn opts1 opts2 (inc depth))
             (= opts1 opts2 nil))
         (map-fields-equal? flds1 flds2 depth debug-fn equal-fn))))
