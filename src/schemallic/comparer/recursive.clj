(ns schemallic.comparer.recursive
  (:require
   [schema.core :as s]
   [schemallic.comparer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliDebugFn MalliEqualityFn MalliObject]]))

(s/defn regex-schema-equal? :- s/Bool
  "Compares two regex schemas by comparing their pattern parts"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [result (equal-fn (second malli-1) (second malli-2) (inc depth))]
    (if result
      true
      (debug-mismatch debug-fn "Regex schema mismatch:" malli-1 malli-2))))

(s/defn vector-equal? :- s/Bool
  "Compares two vectors element-wise with recursive equality checking"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [result (and (= (count malli-1) (count malli-2))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) malli-1 malli-2)))]
    (if result
      true
      (debug-mismatch debug-fn "Vector mismatch:" malli-1 malli-2))))

(s/defn collection-equal? :- s/Bool
  "Compares two collections element-wise with recursive equality checking"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [result (and (= (count malli-1) (count malli-2))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) malli-1 malli-2)))]
    (if result
      true
      (debug-mismatch debug-fn "Coll mismatch:" malli-1 malli-2))))

(s/defn map-fields-equal? :- s/Bool
  "Compares map field collections by checking keys match and values are equal"
  [fields-1 :- MalliObject
   fields-2 :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [keys-1 (map first fields-1)
        keys-2 (map first fields-2)]
    (cond
      (not= (set keys-1) (set keys-2))
      (debug-mismatch debug-fn "Different map keys:" (set keys-1) (set keys-2))

      :else
      (every? (fn [k]
                (let [fa (second (first (filter #(= (first %) k) fields-1)))
                      fb (second (first (filter #(= (first %) k) fields-2)))]
                  (if (equal-fn fa fb (inc depth))
                    true
                    (debug-mismatch debug-fn "Mismatch at key:" k))))
              keys-1))))

(s/defn map-schema-equal? :- s/Bool
  "Compares two map schemas by extracting and comparing their field definitions"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [fields-1 (rest malli-1)
        fields-2 (rest malli-2)]
    (map-fields-equal? fields-1 fields-2 depth debug-fn equal-fn)))