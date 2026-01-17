(ns schemallic.generator.primitive-generators
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s])
  (:import
   [java.util Date]))

(def alpha-chars
  "Sequence of characters a-z, A-Z, and 0-9 for random string generation"
  (concat (map char (range 97 123))   ; a-z
          (map char (range 65 91))    ; A-Z
          (map char (range 48 58))))  ; 0-9

(def prim-preds
  "List of primitive Schema predicates used for generating random schemas"
  [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any])

(def fn-preds
  "Collection of common function predicates for testing"
  [fn? pos? even? odd? string? integer? number? boolean? keyword? symbol? uuid? inst? any? nil?])

(s/defn random-integer
  "Generates a random integer with 1..5 digits equally likely, positive or negative."
  []
  (let [len (rand-nth (range 1 6))
        min (if (= len 1) 0 (long (Math/pow 10 (dec len))))
        max (dec (long (Math/pow 10 len)))
        n (+ min (rand-int (inc (- max min))))
        sign (rand-nth [1 -1])]
    (* sign n)))

(s/defn random-float
  "Generates a random float with integer part 1..5 digits equally likely."
  []
  (let [int-part (random-integer)
        frac (/ (rand-int 1000) 1000.0)]
    (+ int-part frac)))

(s/defn random-string
  "Generates a random string of length 1..7 equally likely."
  []
  (let [len (rand-nth (range 1 8))]
    (join (repeatedly len #(rand-nth alpha-chars)))))

(s/defn random-keyword
  "Generates a random keyword of length 1..7 equally likely."
  []
  (keyword (random-string)))

(s/defn random-symbol
  "Generates a random symbol of length 1..7 equally likely."
  []
  (symbol (random-string)))

(s/defn random-bool
  "Generates a random boolean"
  []
  (rand-nth [true false]))

(s/defn random-inst
  "Generates a random java.util.Date within ±10 years of now."
  []
  (let [years 10
        ms-per-year (* 365 24 60 60 1000)
        range-ms (* years ms-per-year)
        offset (long (- (* (rand 2) range-ms) range-ms))]
    (Date. (+ (System/currentTimeMillis) offset))))

(s/defn random-set
  "Generates a random set containing one schema type or nil"
  []
  (rand-nth [#{s/Str} #{s/Int} #{s/Num} #{s/Bool} #{s/Keyword} #{s/Symbol} #{s/Uuid} #{s/Inst} #{s/Any} #{nil}]))

(s/defn random-atomic-value
  "Generates a random atomic value (string, integer, float, bool, keyword, symbol, uuid, inst, set, or nil)"
  []
  (rand-nth
   [(random-string)
    (random-integer)
    (random-float)
    (random-bool)
    (random-keyword)
    (random-symbol)
    (random-uuid)
    (random-inst)
    (random-set)
    nil]))

(s/defn random-pred
  "Returns a random primitive predicate from prim-preds"
  []
  (rand-nth prim-preds))

(s/defn random-fn
  "Returns a random schema function predicate (s/pred)"
  []
  (s/pred (rand-nth fn-preds)))