(ns schemallic.generator.schema
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s]
   [schemallic.generator.primitive :refer [alpha-chars
                                           random-atomic-value
                                           random-bool
                                           random-float
                                           random-fn
                                           random-inst
                                           random-integer
                                           random-keyword
                                           random-pred
                                           random-set
                                           random-string
                                           random-symbol]]))

(def RandomValueFn (s/=> s/Schema s/Int (s/=> s/Schema s/Int s/Int)))
(def RandomSchemaFn (s/=> s/Schema s/Int s/Int))

(s/defn random-cond-pre :- s/Schema
  "Generates a random s/cond-pre schema with multiple alternatives"
  [depth :- s/Int
   random-schema :- RandomSchemaFn
   random-value :- RandomValueFn]
  (let [n (+ 2 (rand-int 3))
        schemas (repeatedly n #(random-value (dec depth) random-schema))]
    (apply s/cond-pre schemas)))

(s/defn random-constrained :- s/Schema
  "Generates a random s/constrained schema with a random predicate and optional name"
  [depth :- s/Int
   random-schema :- RandomSchemaFn
   random-value :- RandomValueFn]
  (let [inner-schema (random-value (dec depth) random-schema)
        pred         random-pred
        include-name? (< (rand) 0.4)
        pred-name    (when include-name?
                       (rand-nth [(random-string)
                                  (keyword (random-string))
                                  (symbol (random-string))]))]
    (if pred-name
      (s/constrained inner-schema pred pred-name)
      (s/constrained inner-schema pred))))

(s/defn random-eq :- s/Schema
  "Generates a random s/eq schema with a random atomic value"
  []
  (s/eq (random-atomic-value)))

(s/defn random-enum :- s/Schema
  "Generates a random s/enum schema with 2–5 distinct values of random type"
  []
  (let [type-choice (rand-nth [:string :int :number :boolean :keyword :symbol :uuid :inst :set])
        count (+ 2 (rand-int 4))
        gen-fn (case type-choice
                 :string  random-string
                 :int     random-integer
                 :number  random-float
                 :boolean random-bool
                 :keyword random-keyword
                 :symbol  random-symbol
                 :uuid    random-uuid
                 :inst    random-inst
                 :set     random-set)]
    (apply s/enum
           (take count
                 (distinct
                  (repeatedly 20 gen-fn))))))

(s/defn random-maybe :- s/Schema
  "Generates a random s/maybe schema"
  [depth :- s/Int
   random-schema :- RandomSchemaFn
   random-value :- RandomValueFn]
  (s/maybe (random-value (dec depth) random-schema)))

(s/defn random-conditional :- s/Schema
  "Generates a random s/conditional schema with predicates and optional else branch"
  [depth :- s/Int
   random-schema :- RandomSchemaFn
   random-value :- RandomValueFn]
  (let [n (inc (rand-int 3))
        pairs (mapcat
               (fn [_]
                 [random-pred
                  (random-value (dec depth) random-schema)])
               (range n))
        include-else? (< (rand) 0.5)
        else-symbol   (when include-else?
                        (symbol (random-string)))]
    (if include-else?
      (apply s/conditional (concat pairs [else-symbol]))
      (apply s/conditional pairs))))

(s/defn random-re :- s/Schema
  "Generates a random regular expression pattern"
  []
  (let [chars alpha-chars
        quantifiers ["*" "+" "?" ""]
        n (+ 2 (rand-int 5))
        piece #(str (rand-nth chars) (rand-nth quantifiers))
        group #(if (< (rand) 0.3)
                 (str "(" (piece) ")")
                 (piece))]
    (re-pattern (join (repeatedly n group)))))

(s/defn random-vector :- s/Schema
  "Generates a random vector schema"
  [depth :- s/Int
   random-schema :- RandomSchemaFn
   random-value :- RandomValueFn]
  (let [elem-schema (random-value (dec depth) random-schema)]
    [elem-schema]))

(s/defn random-map-of :- s/Schema
  "Generates a random map-of schema"
  [depth :- s/Int
   random-schema :- RandomSchemaFn
   random-value :- RandomValueFn]
  (let [k-schema (random-pred)
        v-schema (random-value (dec depth) random-schema)]
    {k-schema v-schema}))

(s/defn random-map :- s/Schema
  "Generates a random map schema or s/Str if depth exhausted"
  [depth :- s/Int
   random-schema :- RandomSchemaFn]
  (if (pos? depth)
    (random-schema (dec depth))
    s/Str))

(s/defn random-schema-value :- s/Schema
  "Generates a random schema value using available schema constructors, with controlled depth.
   - depth <= 0: Generates atomic values (e.g., predicates, enums, etc.)
   - depth == 1: Generates schemas that are collections of atomic values (e.g., maps, vectors)
   - depth > 1: Generates schemas that may contain nested collections (e.g., nested maps, vectors, conditionals)"
  [depth :- s/Int
   random-schema :- RandomSchemaFn]
  (if (<= depth 0)
    (rand-nth [(random-pred)
               (random-eq)
               (random-enum)
               (random-fn)
               (random-re)])
    (let [choice (rand-nth [:pred :cond-pre :constrained :eq :enum :maybe :conditional :fn :re :vector :map-of :map])]
      (case choice
        :pred (random-pred)
        :cond-pre (if (> depth 1)
                    (random-cond-pre depth random-schema random-schema-value)
                    (random-eq))
        :constrained (random-constrained depth random-schema random-schema-value)
        :eq (random-eq)
        :enum (random-enum)
        :maybe (random-maybe depth random-schema random-schema-value)
        :conditional (if (> depth 1)
                       (random-conditional depth random-schema random-schema-value)
                       (random-eq))
        :fn (random-fn)
        :re (random-re)
        :vector (random-vector depth random-schema random-schema-value)
        :map-of (random-map-of depth random-schema random-schema-value)
        :map (random-map depth random-schema)))))