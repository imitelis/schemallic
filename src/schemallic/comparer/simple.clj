(ns schemallic.comparer.simple
  (:require
   [schema.core :as s]
   [schemallic.comparer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliDebugFn MalliObject]])
  (:import
   [java.util.regex Pattern]))

(s/defn regex-equal? :- s/Bool
  "Compares two Pattern objects by their string representations"
  [re-1     :- Pattern
   re-2     :- Pattern
   debug-fn :- MalliDebugFn]
  (let [result (= (str re-1) (str re-2))]
    (if result
      true
      (debug-mismatch debug-fn "Regex mismatch:" re-1 re-2))))

(s/defn enum-schema-equal? :- s/Bool
  "Compares two enum schemas by checking if their value sets are equal"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [result (= (set (rest malli-1)) (set (rest malli-2)))]
    (if result
      true
      (debug-mismatch debug-fn "Enum mismatch:" malli-1 malli-2))))

(s/defn value-equal? :- s/Bool
  "Compares two values using simple equality (=)"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [result (= malli-1 malli-2)]
    (if result
      true
      (debug-mismatch debug-fn "Value mismatch:" malli-1 malli-2))))