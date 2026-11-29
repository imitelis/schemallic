(ns ^:no-doc schemallic.generator.primitive
  "Random primitive values and Schema predicates.

   Generates atomic values (strings, ints, floats, keywords, insts, uuids,
   ...) feeding `random-edn`, plus `schema.core` predicates (`s/Int`, `s/Str`, ...)
   and `(s/pred f)` wrappers for random-schema generation."
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s])
  (:import
   [java.time Instant]
   [java.util Date]))

(def alpha-num-chars
  "Sequence of characters `a-z`, `A-Z`, and `0-9` for random string generation."
  (concat (map char (range 97 123))
          (map char (range 65 91))
          (map char (range 48 58))))

(def ^:private prim-preds
  "List of primitive Schema predicates used for generating random schemas."
  [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any])

(def ^:private comm-preds
  "Collection of common function predicates for testing."
  [fn? pos? even? odd? string? integer? number? boolean? keyword? symbol? uuid? inst? any? nil?])

(s/defn random-integer :- s/Int
  "Generates a random integer with 1..5 digits equally likely,
   positive or negative."
  []
  (let [len (rand-nth (range 1 6))
        min-val (if (= len 1) 0 (long (Math/pow 10 (dec len))))
        max-val (dec (long (Math/pow 10 len)))
        magn (+ min-val (rand-int (inc (- max-val min-val))))
        sign (rand-nth [1 -1])]
    (* sign magn)))

(s/defn random-float :- s/Num
  "Generates a random float with integer part 1..5 digits
   equally likely."
  []
  (let [int-part (random-integer)
        float-part (/ (rand-int 1000) 1000.0)]
    (+ int-part float-part)))

(s/defn random-string :- s/Str
  "Generates a random string of length 1..7 equally likely."
  []
  (let [len (rand-nth (range 1 8))]
    (join (repeatedly len #(rand-nth alpha-num-chars)))))

(s/defn random-keyword :- s/Keyword
  "Generates a random keyword of length 1..7 equally likely."
  []
  (keyword (random-string)))

(s/defn random-symbol :- s/Symbol
  "Generates a random symbol of length 1..7 equally likely."
  []
  (symbol (random-string)))

(s/defn random-bool :- s/Bool
  "Generates a random boolean."
  []
  (rand-nth [true false]))

(s/defn random-inst :- s/Inst
  "Generates a random java.util.Date within ±10 years of now."
  []
  (let [years 10
        ms-per-year (* 365 24 60 60 1000)
        range-ms (* years ms-per-year)
        offset (long (- (* (rand 2) range-ms) range-ms))]
    (Date/from (Instant/ofEpochMilli (+ (System/currentTimeMillis) offset)))))

(s/defn random-set :- #{s/Any}
  "Returns a single-element set wrapping a random Schema primitive type
   (e.g. `#{s/Int}`, `#{s/Str}`)."
  []
  (rand-nth
   [#{s/Str}
    #{s/Int}
    #{s/Num}
    #{s/Bool}
    #{s/Keyword}
    #{s/Symbol}
    #{s/Uuid}
    #{s/Inst}
    #{s/Any}
    #{nil}]))

(s/defn random-atomic-value :- (s/maybe s/Any)
  "Generates a random atomic value (string, integer, float, bool,
   keyword, symbol, uuid, inst, or nil)"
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
    nil]))

(s/defn random-pred :- s/pred
  "Returns a random Schema primitive type from `prim-preds`
   (e.g. `s/Int`, `s/Str`, `s/Bool` -- not Clojure predicates)."
  []
  (rand-nth prim-preds))

(s/defn random-fn :- s/pred
  "Returns `(s/pred f)` where `f` is a randomly chosen function from `comm-preds`."
  []
  (s/pred (rand-nth comm-preds)))
