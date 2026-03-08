(ns schemallic.comparer.recursive
  (:require
   [schema.core :as s]
   [schemallic.comparer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliDebugFn MalliEqualityFn MalliObject]]))

(s/defn regex-schema-equal? :- s/Bool
  "Compares two regex schemas by comparing their pattern parts"
  [malli-a    :- MalliObject
   malli-b    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [result (equal-fn (second malli-a) (second malli-b) (inc depth))]
    (if result
      true
      (debug-mismatch debug-fn "Regex schema mismatch:" malli-a malli-b))))

(s/defn vector-equal? :- s/Bool
  "Compares two vectors element-wise with recursive equality checking"
  [malli-a    :- MalliObject
   malli-b    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [result (and (= (count malli-a) (count malli-b))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) malli-a malli-b)))]
    (if result
      true
      (debug-mismatch debug-fn "Vector mismatch:" malli-a malli-b))))

(s/defn collection-equal? :- s/Bool
  "Compares two collections element-wise with recursive equality checking"
  [malli-a    :- MalliObject
   malli-b    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [result (and (= (count malli-a) (count malli-b))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) malli-a malli-b)))]
    (if result
      true
      (debug-mismatch debug-fn "Coll mismatch:" malli-a malli-b))))

(s/defn map-fields-equal? :- s/Bool
  "Compares map field collections by checking keys match and values are equal"
  [fields-a :- MalliObject
   fields-b :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [keys-a (map first fields-a)
        keys-b (map first fields-b)]
    (cond
      (not= (set keys-a) (set keys-b))
      (debug-mismatch debug-fn "Different map keys:" (set keys-a) (set keys-b))

      :else
      (every? (fn [k]
                (let [fa (second (first (filter #(= (first %) k) fields-a)))
                      fb (second (first (filter #(= (first %) k) fields-b)))]
                  (if (equal-fn fa fb (inc depth))
                    true
                    (debug-mismatch debug-fn "Mismatch at key:" k))))
              keys-a))))

(s/defn map-schema-equal? :- s/Bool
  "Compares two map schemas by extracting and comparing their field definitions"
  [malli-a    :- MalliObject
   malli-b    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [fields-a (rest malli-a)
        fields-b (rest malli-b)]
    (map-fields-equal? fields-a fields-b depth debug-fn equal-fn)))