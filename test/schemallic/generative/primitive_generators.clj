(ns schemallic.generative.primitive-generators
  (:require
   [schema.core :as s])
  (:import [java.util Date]))

;; Random value generators
(def alpha-chars
  (concat (map char (range 97 123))
          (map char (range 65 91))
          (map char (range 48 58))))

(s/defn random-num
  []
  (if (< (rand) 0.5)
    (rand-int 10000)
    (let [f (* (rand) 1000)]
      (/ (Math/round (* f 1000)) 1000.0))))

(s/defn random-str
  ([] (random-str 3))
  ([n]
   (apply str (repeatedly n #(rand-nth alpha-chars)))))

(s/defn random-keyword
  ([] (random-keyword 3))
  ([n]
   (keyword (random-str n))))

(s/defn random-symbol
  ([] (random-symbol 3))
  ([n]
   (symbol (random-str n))))

(s/defn random-bool
  []
  (rand-nth [true false]))

(s/defn random-inst
  []
  (Date. (+ (.getTime (Date.)) (rand-int 1000000000))))

(s/defn random-set
  []
  (rand-nth [#{s/Str} #{s/Int} #{s/Num} #{s/Bool} #{s/Keyword} #{s/Symbol} #{s/Uuid} #{s/Inst} #{s/Any} #{nil}]))

(s/defn random-atomic-value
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

(def named-fn-preds
  [fn? pos? even? odd? string? integer? number? boolean? keyword? symbol? uuid? inst? any? nil?])
