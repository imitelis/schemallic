(ns schemallic.equalizer.recursive
  (:require
   [schema.core :as s]
   [schemallic.equalizer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliObject]]))

(s/defn regex-schema-equal? :- s/Bool
  "Compares two regex schemas by comparing their pattern parts"
  [a :- MalliObject
   b :- MalliObject
   depth :- s/Int
   equal-fn :- (s/=> s/Bool MalliObject MalliObject s/Int)]
  (equal-fn (second a) (second b) (inc depth)))

(s/defn vector-equal? :- s/Bool
  "Compares two vectors element-wise with recursive equality checking"
  [a :- MalliObject
   b :- MalliObject
   depth :- s/Int
   debug-fn :- (s/pred fn?)
   equal-fn :- (s/=> s/Bool MalliObject MalliObject s/Int)]
  (let [result (and (= (count a) (count b))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) a b)))]
    (if result
      true
      (debug-mismatch debug-fn "Vector mismatch:" a b))))

(s/defn collection-equal? :- s/Bool
  "Compares two collections element-wise with recursive equality checking"
  [a :- MalliObject
   b :- MalliObject
   depth :- s/Int
   debug-fn :- (s/pred fn?)
   equal-fn :- (s/=> s/Bool MalliObject MalliObject s/Int)]
  (let [result (and (= (count a) (count b))
                    (every? true? (map #(equal-fn %1 %2 (inc depth)) a b)))]
    (if result
      true
      (debug-mismatch debug-fn "Coll mismatch:" a b))))

(s/defn map-fields-equal? :- s/Bool
  "Compares map field collections by checking keys match and values are equal"
  [fields-a
   fields-b
   depth :- s/Int
   debug-fn :- (s/pred fn?)
   equal-fn :- (s/=> s/Bool MalliObject MalliObject s/Int)]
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
  [a :- MalliObject
   b :- MalliObject
   depth :- s/Int
   debug-fn :- (s/pred fn?)
   equal-fn :- (s/=> s/Bool MalliObject MalliObject s/Int)]
  (let [fields-a (rest a)
        fields-b (rest b)]
    (map-fields-equal? fields-a fields-b depth debug-fn equal-fn)))