(ns ^:no-doc schemallic.comparator.recursive
  "Recursive schema comparisons used by malli-equal?.

   Element-wise comparison of collections, map fields, map schemas, and regex
   schemas, threading equal-fn and depth through for debug indentation and
   recursion termination."
  (:require
   [schema.core :as s]
   [schemallic.comparator.debug :refer [debug-mismatch]]
   [schemallic.transforms.malli :refer [entries->map]]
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

(s/defn collection-values-equal? :- s/Bool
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

(s/defn field-values-equal? :- s/Bool
  "Checks that for each key in keys-to-check, field values in map1 and map2 are equal."
  [keys-to-check :- [s/Keyword]
   map1          :- MObject
   map2          :- MObject
   depth         :- s/Int
   debug-fn      :- MDebugFn
   equal-fn      :- MEqualFn]
  (every? (fn [k]
            (if (equal-fn (get map1 k) (get map2 k) (inc depth))
              true
              (debug-mismatch debug-fn "Mismatch at key:" k)))
          keys-to-check))

(s/defn map-fields-equal? :- s/Bool
  "Compares map field collections: keys must match exactly; shared fields compared via equal-fn"
  [m1       :- MObject
   m2       :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [map1 (entries->map m1)
        map2 (entries->map m2)
        keys1 (keys map1)
        keys2 (keys map2)]
    (cond
      (not= (set keys1) (set keys2))
      (debug-mismatch debug-fn "Different map keys:" (set keys1) (set keys2))

      :else
      (field-values-equal? keys1 map1 map2 depth debug-fn equal-fn))))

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
        entries1 (if opts1 (drop 2 m1) (rest m1))
        entries2 (if opts2 (drop 2 m2) (rest m2))]
    (and (if (and opts1 opts2) (equal-fn opts1 opts2 (inc depth))
             (and (nil? opts1) (nil? opts2)))
         (map-fields-equal? entries1 entries2 depth debug-fn equal-fn))))
