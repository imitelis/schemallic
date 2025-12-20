(ns schemallic.generative.value-generators
  (:require
   [schema.core :as s]
   [schemallic.generative.primitive-generators :refer [alpha-chars
                                                       named-fn-preds
                                                       random-atomic-value
                                                       random-bool random-inst
                                                       random-keyword
                                                       random-num random-set
                                                       random-str
                                                       random-symbol]]))

;; Random Schema constructors
(s/defn random-pred
  []
  (rand-nth [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any]))

(s/defn random-cond-pre
  [random-value depth random-schema]
  (let [n (+ 2 (rand-int 3))
        schemas (repeatedly n #(random-value (dec depth) random-schema))]
    (apply s/cond-pre schemas)))

(s/defn random-constrained
  [random-value depth random-schema]
  (let [inner-schema (random-value (dec depth) random-schema)
        pred         (rand-nth named-fn-preds)
        include-name? (< (rand) 0.4)
        pred-name    (when include-name?
                       (rand-nth [(random-str 4)
                                  (keyword (random-str 4))
                                  (symbol (random-str 4))]))]
    (if pred-name
      (s/constrained inner-schema pred pred-name)
      (s/constrained inner-schema pred))))

(s/defn random-eq
  []
  (s/eq (random-atomic-value)))

(s/defn random-enum
  []
  (let [type-choice (rand-nth [:string :number :boolean :keyword :symbol :uuid :inst :set])
        count (+ 2 (rand-int 4))
        gen-fn (case type-choice
                 :string  #(random-str)
                 :number  #(random-num)
                 :boolean #(random-bool)
                 :keyword #(random-keyword)
                 :symbol  #(random-symbol)
                 :uuid    #(random-uuid)
                 :inst    #(random-inst)
                 :set     #(random-set))]
    (apply s/enum
           (take count
                 (distinct
                  (repeatedly 20 gen-fn))))))

(s/defn random-maybe
  [random-value depth random-schema]
  (s/maybe (random-value (dec depth) random-schema)))

(s/defn random-conditional
  [random-value depth random-schema]
  (let [n (+ 1 (rand-int 3))
        pairs (mapcat
               (fn [_]
                 [(rand-nth named-fn-preds)
                  (random-value (dec depth) random-schema)])
               (range n))
        include-else? (< (rand) 0.5)
        else-symbol   (when include-else?
                        (symbol (random-str 4)))]
    (if include-else?
      (apply s/conditional (concat pairs [else-symbol]))
      (apply s/conditional pairs))))

(s/defn random-fn
  []
  (s/pred (rand-nth named-fn-preds)))

(s/defn random-re
  []
  (let [chars alpha-chars
        quantifiers ["*" "+" "?" ""]
        n (+ 2 (rand-int 5))
        piece #(str (rand-nth chars) (rand-nth quantifiers))
        group #(if (< (rand) 0.3)
                 (str "(" (piece) ")")
                 (piece))]
    (re-pattern (apply str (repeatedly n group)))))

(s/defn random-vector
  [random-value depth random-schema]
  (let [elem-schema (random-value (dec depth) random-schema)]
    [elem-schema]))

(s/defn random-map-of
  [random-value depth random-schema]
  (let [k-schema (random-pred)
        v-schema (random-value (dec depth) random-schema)]
    {k-schema v-schema}))

(s/defn random-map
  [depth random-schema]
  (if (pos? depth)
    (random-schema (dec depth))
    s/Str))

;; Generate random Schema values
(s/defn random-value
  [depth random-schema]
  (let [choice (rand-nth [:pred :cond-pre :constrained :eq :enum :maybe :conditional :fn :re :vector :map-of :map])]
    (cond
      (= choice :pred) (random-pred)
      (= choice :cond-pre) (random-cond-pre random-value depth random-schema)
      (= choice :constrained) (random-constrained random-value depth random-schema)
      (= choice :eq) (random-eq)
      (= choice :enum) (random-enum)
      (= choice :maybe) (random-maybe random-value depth random-schema)
      (= choice :conditional) (random-conditional random-value depth random-schema)
      (= choice :fn) (random-fn)
      (= choice :re) (random-re)
      (= choice :vector) (random-vector random-value depth random-schema)
      (= choice :map-of) (random-map-of random-value depth random-schema)
      (= choice :map) (random-map depth random-schema))))