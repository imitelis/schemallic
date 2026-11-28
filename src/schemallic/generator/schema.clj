(ns ^:no-doc schemallic.generator.schema
  "Random schema.core schema generation.

   Builds random schemas (map, vector, map-of, enum, conditional, constrained,
   ...) with controlled depth for generator.core/random-schema. The heavy
   recursive schema constructors live here rather than in generator.core."
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s]
   [schemallic.generator.key :refer [distinct-random-keys maybe-optional-key]]
   [schemallic.generator.primitive :refer [alpha-num-chars random-atomic-value
                                           random-bool random-float random-fn
                                           random-inst random-integer
                                           random-keyword random-pred random-set
                                           random-string random-symbol]]
   [schemallic.types.schema :refer [RandGenFn RandSchGenFn RandValGenFn]]))

(def ^:private regex-quants
  "Common regex quantifiers for random pattern generation"
  ["*" "+" "?" ""])

(s/defn random-eq :- s/Schema
  "Generates a random s/eq schema with a random atomic value"
  []
  (s/eq (random-atomic-value)))

(s/defn random-enum :- s/Schema
  "Generates a random s/enum schema requesting 2-5 values of a randomly chosen
   type; small valuespaces may yield fewer distinct values"
  []
  (let [type-choice (rand-nth [:string :int :number :boolean
                               :keyword :symbol :uuid :inst :set])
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
  (let [charset alpha-num-chars
        re-quants regex-quants
        len (+ 2 (rand-int 5))
        piece #(str (rand-nth charset) (rand-nth re-quants))
        group #(if (< (rand) 0.3)
                 (str "(" (piece) ")")
                 (piece))]
    (re-pattern (join (repeatedly len group)))))

(s/defn random-maybe :- s/Schema
  "Generates a random s/maybe schema"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn
   rand-val :- RandValGenFn]
  (s/maybe (rand-val (dec depth) rand-sch)))

(s/defn random-conditional :- s/Schema
  "Generates a random s/conditional schema with predicates and optional else branch"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn
   rand-val  :- RandValGenFn]
  (let [len (inc (rand-int 3))
        pairs (mapcat
               (fn [_idx]
                 [random-pred
                  (rand-val (dec depth) rand-sch)])
               (range len))
        include-else? (< (rand) 0.5)]
    (if include-else?
      (apply s/conditional (concat pairs [:else s/Any]))
      (apply s/conditional pairs))))

(s/defn random-cond-pre :- s/Schema
  "Generates a random s/cond-pre schema with multiple alternatives"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn
   rand-val :- RandValGenFn]
  (let [n (+ 2 (rand-int 3))
        schemas (repeatedly n #(rand-val (dec depth) rand-sch))]
    (apply s/cond-pre schemas)))

(s/defn random-constrained :- s/Schema
  "Generates a random s/constrained schema with a random predicate and optional name"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn
   rand-val :- RandValGenFn]
  (let [inner-sch (rand-val (dec depth) rand-sch)
        pred         random-pred
        include-name? (< (rand) 0.4)
        pred-name    (when include-name?
                       (rand-nth [(random-string)
                                  (keyword (random-string))
                                  (symbol (random-string))]))]
    (if pred-name
      (s/constrained inner-sch pred pred-name)
      (s/constrained inner-sch pred))))

(s/defn random-vector :- s/Schema
  "Generates a random vector schema"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn
   rand-val :- RandValGenFn]
  (let [elem-sch (rand-val (dec depth) rand-sch)]
    [elem-sch]))

(s/defn random-map-of :- s/Schema
  "Generates a random map-of schema"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn
   rand-val :- RandValGenFn]
  (let [key-sch (random-pred)
        val-sch (rand-val (dec depth) rand-sch)]
    {key-sch val-sch}))

(s/defn random-map :- s/Schema
  "Generates a random map schema with 1–4 keys; falls back to s/Str when depth is 0"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn]
  (if (pos? depth)
    (rand-sch (inc (rand-int 4)) (dec depth))
    s/Str))

(s/defn random-with-depth :- s/Schema
  "Helper to call a recursive generator only if depth > 1, otherwise fallback to random-eq."
  [depth    :- s/Int
   gen      :- RandGenFn
   rand-sch :- RandSchGenFn
   rand-val :- RandValGenFn]
  (if (> depth 1)
    (gen depth rand-sch rand-val)
    (random-eq)))

(s/defn random-schema-value :- s/Schema
  "Generates a random schema value using available schema constructors, with controlled depth.
   - depth <= 0: Generates atomic values (e.g., predicates, enums, etc.)
   - depth == 1: Generates schemas that are collections of atomic values (e.g., maps, vectors)
   - depth > 1: Generates schemas that may contain nested collections (e.g., nested maps, 
   vectors, conditionals)"
  [depth    :- s/Int
   rand-sch :- RandSchGenFn]
  (if (<= depth 0)
    (rand-nth [(random-pred)
               (random-eq)
               (random-enum)
               (random-fn)
               (random-re)
               (random-atomic-value)])
    (let [choice (rand-nth [:eq :enum :pred :re :fn :maybe :conditional
                            :cond-pre :constrained :vector :map-of :map])]
      (case choice
        :eq          (random-eq)        ;; leaf: value equality
        :enum        (random-enum)      ;; leaf: enumerated values
        :pred        (random-pred)      ;; leaf: predicate function
        :re          (random-re)        ;; leaf: regex pattern
        :fn          (random-fn)        ;; leaf: raw function
        :maybe       (random-maybe depth rand-sch random-schema-value)
        :conditional (random-with-depth depth random-conditional rand-sch random-schema-value)
        :cond-pre    (random-with-depth depth random-cond-pre rand-sch random-schema-value)
        :constrained (random-constrained depth rand-sch random-schema-value)
        :vector      (random-vector depth rand-sch random-schema-value)
        :map-of      (random-map-of depth rand-sch random-schema-value)
        :map         (random-map depth rand-sch)))))

(s/defn random-schema-entry :- s/Schema
  "Generates a single schema entry as a key-value pair.
   - The key is optionally wrapped as an optional key.
   - The value is generated based on the depth:
   - If depth <= 0, generates an atomic schema value.
   - Otherwise, generates a nested schema using the provided schema generator function.
   - Sub-maps get a random key count between 1..num-keys to keep the tree manageable."
  [key-name    :- s/Str
   depth       :- s/Int
   num-keys    :- s/Int
   rand-sch-fn :- (s/=> s/Schema s/Int RandSchGenFn)]
  [(maybe-optional-key key-name)
   (if (<= depth 0)
     (random-schema-value 0 rand-sch-fn)
     (rand-sch-fn (inc (rand-int (max 1 num-keys))) (dec depth)))])

(s/defn random-schema-map :- s/Schema
  "Generates a map schema with the specified number of keys and depth.
   - Each key is generated using `random-key`.
   - Each value is generated using `random-schema-entry`:
   - The depth controls the level of nesting for the schema.
   - At least one key gets the full depth; the rest are weighted toward
     shallow (mostly 0–1, occasionally 2, rarely 3).
   - The number of keys determines the size of the map."
  [num-keys :- s/Int
   depth    :- s/Int
   rand-sch :- s/Schema]
  (let [schema-keys (distinct-random-keys num-keys)
        ;; At least one key gets the full depth; the rest are weighted toward
        ;; shallow (mostly 0-1, occasionally 2, rarely 3).
        depths (if (pos? depth)
                 (take num-keys
                       (cons depth
                             (repeatedly (dec num-keys)
                                         #(min (rand-nth [0 0 0 0 1 1 1 2 2 3])
                                               depth))))
                 (repeat num-keys 0))]
    (into {}
          (map (fn [k d]
                 (random-schema-entry k d num-keys rand-sch))
               schema-keys depths))))
