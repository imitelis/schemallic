(ns schemallic.generator.value-generators
  (:require
   [schema.core :as s]
   [schemallic.generator.primitive-generators :refer [alpha-chars
                                                      random-atomic-value
                                                      random-bool
                                                      random-fn
                                                      random-inst
                                                      random-keyword random-num
                                                      random-pred
                                                      random-primitive random-set
                                                      random-str
                                                      random-symbol]]))

(s/defn random-cond-pre
  "Generates a random s/cond-pre schema with multiple alternatives"
  [random-value depth random-schema]
  (let [n (+ 2 (rand-int 3))
        schemas (repeatedly n #(random-value (dec depth) random-schema))]
    (apply s/cond-pre schemas)))

(s/defn random-constrained
  "Generates a random s/constrained schema with a random predicate and optional name"
  [random-value depth random-schema]
  (let [inner-schema (random-value (dec depth) random-schema)
        pred         (random-pred)
        include-name? (< (rand) 0.4)
        pred-name    (when include-name?
                       (rand-nth [(random-str 4)
                                  (keyword (random-str 4))
                                  (symbol (random-str 4))]))]
    (if pred-name
      (s/constrained inner-schema pred pred-name)
      (s/constrained inner-schema pred))))

(s/defn random-eq
  "Generates a random s/eq schema with a random atomic value"
  []
  (s/eq (random-atomic-value)))

(s/defn random-enum
  "Generates a random s/enum schema with 2–5 distinct values of random type"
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
  "Generates a random s/maybe schema"
  [random-value depth random-schema]
  (s/maybe (random-value (dec depth) random-schema)))

(s/defn random-conditional
  "Generates a random s/conditional schema with predicates and optional else branch"
  [random-value depth random-schema]
  (let [n (+ 1 (rand-int 3))
        pairs (mapcat
               (fn [_]
                 [(random-pred)
                  (random-value (dec depth) random-schema)])
               (range n))
        include-else? (< (rand) 0.5)
        else-symbol   (when include-else?
                        (symbol (random-str 4)))]
    (if include-else?
      (apply s/conditional (concat pairs [else-symbol]))
      (apply s/conditional pairs))))

(s/defn random-re
  "Generates a random regular expression pattern"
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
  "Generates a random vector schema"
  [random-value depth random-schema]
  (let [elem-schema (random-value (dec depth) random-schema)]
    [elem-schema]))

(s/defn random-map-of
  "Generates a random map-of schema with primitive keys and random values"
  [random-value depth random-schema]
  (let [k-schema (random-primitive)
        v-schema (random-value (dec depth) random-schema)]
    {k-schema v-schema}))

(s/defn random-map
  "Generates a random map schema or s/Str if depth exhausted"
  [depth random-schema]
  (if (pos? depth)
    {(random-primitive) (random-schema (dec depth) random-schema)}
    s/Str))

(s/defn random-value
  "Generates a random schema value using available schema constructors"
  [depth random-schema]
  (let [choice (rand-nth [:pred :cond-pre :constrained :eq :enum :maybe :conditional :fn :re :vector :map-of :map])]
    (cond
      (= choice :pred) (random-primitive)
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