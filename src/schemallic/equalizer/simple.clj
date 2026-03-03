(ns schemallic.equalizer.simple
  (:require
   [schema.core :as s]
   [schemallic.equalizer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliObject]])
  (:import
   [java.util.regex Pattern]))

(s/defn regex-equal? :- s/Bool
  "Compares two Pattern objects by their string representations"
  [a :- Pattern
   b :- Pattern
   print-debug :- (s/pred fn?)]
  (let [result (= (str a) (str b))]
    (if result
      true
      (debug-mismatch print-debug "Regex mismatch:" a b))))

(s/defn enum-schema-equal? :- s/Bool
  "Compares two enum schemas by checking if their value sets are equal"
  [a :- MalliObject
   b :- MalliObject
   print-debug :- (s/pred fn?)]
  (let [result (= (set (rest a)) (set (rest b)))]
    (if result
      true
      (debug-mismatch print-debug "Enum mismatch:" a b))))

(s/defn value-equal? :- s/Bool
  "Compares two values using simple equality (=)"
  [a :- MalliObject
   b :- MalliObject
   print-debug :- (s/pred fn?)]
  (let [result (= a b)]
    (if result
      true
      (debug-mismatch print-debug "Value mismatch:" a b))))