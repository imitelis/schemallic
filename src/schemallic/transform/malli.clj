(ns schemallic.transform.malli
  (:require
   [schema.core :as s]
   [schemallic.checks.malli :refer [literal-collection?]]
   [schemallic.checks.schema :refer [atomic-value?]]
   [schemallic.types.malli :refer [MalliCollectionKeywords MalliLiteral
                                   MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaLiteral]]))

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

(def SchemaPrimitives
  #{s/Any s/Bool s/Inst s/Int s/Keyword s/Num s/Str s/Symbol s/Uuid})

(s/defn literal->malli :- MalliLiteral
  "Convert EDN scalar literals to Malli literal-equality schemas.
     
   Non-EDN values (files, collections, records, etc.) are rejected.
   Only simple immutable values allowed (string, number, boolean, keyword, symbol, uuid, nil).
   Pure literal collections are converted to equality predicates."
  [v :- SchemaLiteral]
  (cond
    (atomic-value? v)
    [:= v]

    ;; Special handling for maps (wrap in vector to avoid property confusion)
    (and (map? v) (literal-collection? v))
    [:fn #(= % v)]

    ;; Pure literal collections (no Schema objects inside)
    (and (coll? v) (literal-collection? v))
    [:= v]

    ;; Clean rejection of Schema primitives in sets
    (and (set? v) (some SchemaPrimitives v))
    (throw (ex-info "Sets containing Schema primitives not supported"
                    {:set v
                     :reason "Use direct types (:string, :int) or literal enums (#{:admin :user})"}))

    ;; Also reject Schema wrapper objects in sets
    (and (set? v) (some #(instance? schema.core.Schema %) v))
    (throw (ex-info "Sets containing Schema objects not supported" {:set v}))

    :else
    (throw (ex-info "Unsupported literal value" {:value v :type (type v)}))))

(s/defn primitives->malli :- MalliObject
  "Recursively unwrap single-element vectors of primitive keywords, except at the top-level.
         
   This function traverses Malli schemas and selectively unwraps primitive type vectors 
   like [:string] to :string when appropriate, while preserving correct Malli syntax.
    
   Key behaviors:
    - Top-level schemas: Always preserved as-is (e.g., [:string] stays [:string])
    - Map entries: [:key [:string]] becomes [:key :string] 
    - Optional keys: [:key {:optional true} [:string]] becomes [:key {:optional true} :string]
    - Map-of schemas: Primitives kept as keywords (:keyword, :string, not [:keyword], [:string])
    - Collections: [:vector [:string]] becomes [:vector :string]
    - Nested structures: Recursively processed while maintaining context"
  [malli-schema :- MalliObject]
  (letfn [(walk [s depth]
            (cond
              ;; Not a vector or empty - leave unchanged
              (not (and (vector? s) (seq s)))
              s

              ;; Single primitive at nested depth - unwrap
              (and (= 1 (count s))
                   (MalliPrimitiveKeywords (first s))
                   (pos? depth))
              (first s)

              ;; Map schema - process entries
              (= :map (first s))
              (into [:map]
                    (map (fn [entry]
                           (case (count entry)
                             2 [(first entry) (walk (second entry) (inc depth))]
                             3 [(first entry) (second entry) (walk (nth entry 2) (inc depth))]
                             entry))
                         (rest s)))

              ;; Collection schemas - process children  
              (MalliCollectionKeywords (first s))
              (into [(first s)] (map #(walk % (inc depth)) (rest s)))

              ;; Map-of or other schemas - process children
              :else
              (into [(first s)] (map #(walk % (inc depth)) (rest s)))))]

    (walk malli-schema 0)))