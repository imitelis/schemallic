(ns schemallic.generator.primitive-generators
  (:require
   [clojure.string :as string]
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

(s/defn random-num
  "Generates a random integer or float"
  []
  (if (< (rand) 0.5)
    (rand-int 10000)
    (let [f (* (rand) 1000.0)]
      (/ (Math/round (double (* f 1000.0))) 1000.0))))

(s/defn random-str
  "Generates a random string of length n (default 3)"
  ([] (random-str 3))
  ([n]
   (string/join (repeatedly n #(rand-nth alpha-chars)))))

(s/defn random-keyword
  "Generates a random keyword of length n (default 3)"
  ([] (random-keyword 3))
  ([n]
   (keyword (random-str n))))

(s/defn random-symbol
  "Generates a random symbol of length n (default 3)"
  ([] (random-symbol 3))
  ([n]
   (symbol (random-str n))))

(s/defn random-bool
  "Generates a random boolean"
  []
  (rand-nth [true false]))

(s/defn random-inst
  "Generates a random Date within ~1e9 ms of the current time"
  []
  (Date.
   (+ (System/currentTimeMillis)
      (long (rand-int 1000000000)))))

(s/defn random-set
  "Generates a random set containing one schema type or nil"
  []
  (rand-nth [#{s/Str} #{s/Int} #{s/Num} #{s/Bool} #{s/Keyword} #{s/Symbol} #{s/Uuid} #{s/Inst} #{s/Any} #{nil}]))

(s/defn random-atomic-value
  "Generates a random atomic value (string, number, bool, keyword, symbol, uuid, inst, set, or nil)"
  []
  (rand-nth
   [(random-str)
    (random-num)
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