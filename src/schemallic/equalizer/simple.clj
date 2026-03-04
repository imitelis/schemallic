(ns schemallic.equalizer.simple
  (:require
   [schema.core :as s]
   [schemallic.equalizer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliDebugFn MalliObject]])
  (:import
   [java.util.regex Pattern]))

(s/defn regex-equal? :- s/Bool
  "Compares two Pattern objects by their string representations"
  [a :- Pattern
   b :- Pattern
   debug-fn :- MalliDebugFn]
  (let [result (= (str a) (str b))]
    (if result
      true
      (debug-mismatch debug-fn "Regex mismatch:" a b))))

(s/defn enum-schema-equal? :- s/Bool
  "Compares two enum schemas by checking if their value sets are equal"
  [a :- MalliObject
   b :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [result (= (set (rest a)) (set (rest b)))]
    (if result
      true
      (debug-mismatch debug-fn "Enum mismatch:" a b))))

(s/defn value-equal? :- s/Bool
  "Compares two values using simple equality (=)"
  [a :- MalliObject
   b :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [result (= a b)]
    (if result
      true
      (debug-mismatch debug-fn "Value mismatch:" a b))))