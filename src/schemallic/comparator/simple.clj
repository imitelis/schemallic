(ns ^:no-doc schemallic.comparator.simple
  "Simple leaf-level comparisons used by malli-equal?.

   Equality for Pattern objects, enum value sets, and raw values, each
   reporting mismatches through the debug convention."
  (:require
   [schema.core :as s]
   [schemallic.comparator.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MDebugFn MObject]])
  (:import
   [java.util.regex Pattern]))

(s/defn regex-equal? :- s/Bool
  "Compares two Pattern objects by their string representations"
  [re1     :- Pattern
   re2     :- Pattern
   debug-fn :- MDebugFn]
  (let [result (= (str re1) (str re2))]
    (if result
      true
      (debug-mismatch debug-fn "Regex mismatch:" re1 re2))))

(s/defn enum-schema-equal? :- s/Bool
  "Compares two enum schemas by checking if their value sets are equal"
  [m1    :- MObject
   m2    :- MObject
   debug-fn :- MDebugFn]
  (let [result (= (set (rest m1)) (set (rest m2)))]
    (if result
      true
      (debug-mismatch debug-fn "Enum mismatch:" m1 m2))))

(s/defn value-equal? :- s/Bool
  "Compares two values using simple equality (=)"
  [m1    :- MObject
   m2    :- MObject
   debug-fn :- MDebugFn]
  (let [result (= m1 m2)]
    (if result
      true
      (debug-mismatch debug-fn "Value mismatch:" m1 m2))))
