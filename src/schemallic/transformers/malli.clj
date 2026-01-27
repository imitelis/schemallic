(ns schemallic.transformers.malli
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliLiteral MalliObject]]
   [schemallic.types.schema :refer [SchemaLiteral]]
   [schemallic.validators.malli :refer [literal-collection?]]))

(s/defn branches->malli :- MalliObject
  "Combines a sequence of Malli schema branches into a single schema.
   - If empty, returns [:any].
   - If one element, returns that element directly.
   - Otherwise, wraps them in [:or]."
  [b :- MalliObject]
  (cond
    (empty? b) [:any]
    (= 1 (count b)) (first b)
    :else (into [:or] b)))

(s/defn literal->malli :- MalliLiteral
  "Convert EDN scalar literals to Malli literal-equality schemas.
     
   Non-EDN values (instants, dates, files, collections, records, etc.) are rejected.
   Only simple immutable values allowed (string, number, boolean, keyword, symbol, uuid, nil).
   Pure literal collections are converted to equality predicates."
  [v :- SchemaLiteral]
  (cond
    (or (string? v)
        (number? v)
        (boolean? v)
        (keyword? v)
        (symbol? v))
    [:= v]

    ;; Pure literal collections (no Schema objects inside)
    (and (coll? v) (literal-collection? v))
    [:fn #(= % v)]

    :else
    (throw (ex-info "Unsupported literal value"
                    {:value v :type (type v)}))))

(s/defn primitives->malli :- MalliObject
  "Recursively unwrap single-element vectors of primitive keywords, except at the top-level.
     
   This function traverses Malli schemas and unwraps primitive type vectors like [:string] 
   to just :string when they appear nested within other schema structures, but preserves 
   them at the top level to maintain valid Malli schema format."
  [malli-schema :- MalliObject]
  (letfn [(walk [s depth]
            (cond
              ;; Map: process values
              (and (vector? s) (= :map (first s)))
              (into [:map]
                    (map (fn [entry]
                           (if (vector? entry)
                             [(first entry) (walk (second entry) (inc depth))]
                             entry))
                         (rest s)))

              ;; Map-of: process key and value types
              (and (vector? s) (= :map-of (first s)))
              (let [[_map-of key-type value-type] s]
                [:map-of
                 (walk key-type (inc depth))
                 (walk value-type (inc depth))])

              ;; Vector, set, tuple, maybe, or, and, etc.
              (and (vector? s) (keyword? (first s)) (#{:vector :set :tuple :maybe :or :and} (first s)))
              (into [(first s)]
                    (map #(walk % (inc depth)) (rest s)))

              ;; Single-element primitive vector, nested (depth > 0)
              (and (vector? s)
                   (= 1 (count s))
                   (keyword? (first s))
                   (pos? depth))
              (first s)

              ;; Otherwise, leave as-is
              :else s))]
    (walk malli-schema 0)))