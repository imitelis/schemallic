(ns schemallic.generator.schema
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s]
   [schemallic.generator.primitive :refer [random-atomic-value random-bool
                                           random-float random-fn random-inst
                                           random-integer random-keyword
                                           random-pred random-set
                                           random-string random-symbol]]
   [schemallic.types.base :refer [AlphaNumChars RegexQuants]]
   [schemallic.types.schema :refer [RandGenFn RandSchGenFn RandValGenFn]]))

(s/defn random-eq :- s/Schema
  "Generates a random s/eq schema with a random atomic value"
  []
  (s/eq (random-atomic-value)))

(s/defn random-enum :- s/Schema
  "Generates a random s/enum schema with 2–5 distinct values of random type"
  []
  (let [type-choice (rand-nth [:string :int :number :boolean :keyword :symbol :uuid :inst :set])
        num-vals (+ 2 (rand-int 4))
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
           (take num-vals
                 (distinct
                  (repeatedly 20 gen-fn))))))

(s/defn random-re :- s/Schema
  "Generates a random regular expression pattern"
  []
  (let [alphabet AlphaNumChars
        re-quants RegexQuants
        len (+ 2 (rand-int 5))
        piece #(str (rand-nth alphabet) (rand-nth re-quants))
        group #(if (< (rand) 0.3)
                 (str "(" (piece) ")")
                 (piece))]
    (re-pattern (join (repeatedly len group)))))

(s/defn random-maybe :- s/Schema
  "Generates a random s/maybe schema"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn
   rand-value  :- RandValGenFn]
  (s/maybe (rand-value (dec depth) rand-schema)))

(s/defn random-conditional :- s/Schema
  "Generates a random s/conditional schema with predicates and optional else branch"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn
   rand-value  :- RandValGenFn]
  (let [len (inc (rand-int 3))
        pairs (mapcat
               (fn [_]
                 [random-pred
                  (rand-value (dec depth) rand-schema)])
               (range len))
        include-else? (< (rand) 0.5)
        else-symbol   (when include-else?
                        (symbol (random-string)))]
    (if include-else?
      (apply s/conditional (concat pairs [else-symbol]))
      (apply s/conditional pairs))))

(s/defn random-cond-pre :- s/Schema
  "Generates a random s/cond-pre schema with multiple alternatives"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn
   rand-value  :- RandValGenFn]
  (let [n (+ 2 (rand-int 3))
        schemas (repeatedly n #(rand-value (dec depth) rand-schema))]
    (apply s/cond-pre schemas)))

(s/defn random-constrained :- s/Schema
  "Generates a random s/constrained schema with a random predicate and optional name"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn
   rand-value  :- RandValGenFn]
  (let [inner-schema (rand-value (dec depth) rand-schema)
        pred         random-pred
        include-name? (< (rand) 0.4)
        pred-name    (when include-name?
                       (rand-nth [(random-string) (keyword (random-string)) (symbol (random-string))]))]
    (if pred-name
      (s/constrained inner-schema pred pred-name)
      (s/constrained inner-schema pred))))

(s/defn random-vector :- s/Schema
  "Generates a random vector schema"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn
   rand-value  :- RandValGenFn]
  (let [elem-schema (rand-value (dec depth) rand-schema)]
    [elem-schema]))

(s/defn random-map-of :- s/Schema
  "Generates a random map-of schema"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn
   rand-value  :- RandValGenFn]
  (let [k-schema (random-pred)
        v-schema (rand-value (dec depth) rand-schema)]
    {k-schema v-schema}))

(s/defn random-map :- s/Schema
  "Generates a random map schema or s/Str if depth exhausted"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn]
  (if (pos? depth)
    (rand-schema (dec depth))
    s/Str))

(s/defn random-with-depth
  "Helper to call a recursive generator only if depth > 1, otherwise fallback to random-eq."
  [depth       :- s/Int
   gen         :- RandGenFn
   rand-schema :- RandSchGenFn
   rand-value  :- RandValGenFn]
  (if (> depth 1)
    (gen depth rand-schema rand-value)
    (random-eq)))

(s/defn random-schema-value :- s/Schema
  "Generates a random schema value using available schema constructors, with controlled depth.
   - depth <= 0: Generates atomic values (e.g., predicates, enums, etc.)
   - depth == 1: Generates schemas that are collections of atomic values (e.g., maps, vectors)
   - depth > 1: Generates schemas that may contain nested collections (e.g., nested maps, vectors, conditionals)"
  [depth       :- s/Int
   rand-schema :- RandSchGenFn]
  (if (<= depth 0)
    (rand-nth [(random-pred) (random-eq) (random-enum) (random-fn) (random-re)])
    (let [choice (rand-nth [:eq :enum :pred :re :fn :maybe :conditional :cond-pre :constrained :vector :map-of :map])]
      (case choice
        :eq          (random-eq)
        :enum        (random-enum)
        :pred        (random-pred)
        :re          (random-re)
        :fn          (random-fn)
        :maybe       (random-maybe depth rand-schema random-schema-value)
        :conditional (random-with-depth depth random-conditional
                                        rand-schema random-schema-value)
        :cond-pre    (random-with-depth depth random-cond-pre
                                        rand-schema random-schema-value)
        :constrained (random-constrained depth rand-schema random-schema-value)
        :vector      (random-vector depth rand-schema random-schema-value)
        :map-of      (random-map-of depth rand-schema random-schema-value)
        :map         (random-map depth rand-schema)))))
