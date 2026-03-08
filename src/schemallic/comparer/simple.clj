(ns schemallic.comparer.simple
  (:require
   [schema.core :as s]
   [schemallic.comparer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliDebugFn MalliObject]])
  (:import
   [java.util.regex Pattern]))

(s/defn regex-equal? :- s/Bool
  "Compares two Pattern objects by their string representations"
  [re-a     :- Pattern
   re-b     :- Pattern
   debug-fn :- MalliDebugFn]
  (let [result (= (str re-a) (str re-b))]
    (if result
      true
      (debug-mismatch debug-fn "Regex mismatch:" re-a re-b))))

(s/defn enum-schema-equal? :- s/Bool
  "Compares two enum schemas by checking if their value sets are equal"
  [malli-a    :- MalliObject
   malli-b    :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [result (= (set (rest malli-a)) (set (rest malli-b)))]
    (if result
      true
      (debug-mismatch debug-fn "Enum mismatch:" malli-a malli-b))))

(s/defn value-equal? :- s/Bool
  "Compares two values using simple equality (=)"
  [malli-a    :- MalliObject
   malli-b    :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [result (= malli-a malli-b)]
    (if result
      true
      (debug-mismatch debug-fn "Value mismatch:" malli-a malli-b))))