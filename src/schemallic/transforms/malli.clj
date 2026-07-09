(ns schemallic.transforms.malli
  (:require
   [schema.core :as s]
   [schemallic.checks.base :refer [atomic-value? literal-collection?]]
   [schemallic.types.malli :refer [MCollSet MLiteralMap
                                   MObject MPrimSet]]
   [schemallic.types.schema :refer [SLiteralMap SObject]])
  (:import
   [clojure.lang IObj]))

(s/defn branches->malli :- MObject
  "Combines a sequence of Malli schema branches into a single schema.
   
   - If empty, returns [:any].
   - If one element, returns that element directly.
   - Otherwise, wraps them in [:or]."
  [m :- MObject]
  (cond
    (empty? m) [:any]
    (= 1 (count m)) (first m)
    :else (into [:or] m)))

(defn entries->map
  "Convert a collection of [key value] pairs into a map."
  [entries]
  (into {} (map (fn [e] [(first e) (last e)]) entries)))

(s/defn literal->malli :- MLiteralMap
  "Convert EDN scalar literals to Malli literal-equality schemas.
       
   Non-EDN values (files, collections, records, etc.) are rejected.
   Only simple immutable values allowed (string, number, boolean, keyword, symbol, uuid, nil).
   Pure literal collections are converted to equality predicates."
  [v :- SLiteralMap]
  (cond
    ;; nil → [:nil] (Malli rejects [:= nil])
    (nil? v) [:nil]

    ;; Atomic literals
    (atomic-value? v) [:= v]

    ;; Special handling for maps (wrap in vector to avoid property confusion)
    (and (map? v) (literal-collection? v)) [:fn #(= % v)]

    ;; Pure literal collections (no Schema objects inside)
    (and (coll? v) (literal-collection? v)) [:= v]

    ;; Fallback case for non-literal values
    :else
    (throw (ex-info "Not a pure literal value" {:value v :type (type v)}))))

(defn entry->malli
  "Convert a single Schema map entry [k v] to its Malli representation.

   ^{} reader metadata on entry values becomes entry-level properties in Malli.
   For IObj values (maps, sets, records), metadata is read via (meta v).
   For non-IObj values (e.g. Class objects where ^{} was on a symbol),
   metadata must be provided via the entry-meta map (extracted at macro time
   by extract-entry-metadata and stored under :schemallic/entry-meta).

   Container values (maps, sets) with ^{} keep their metadata as schema-level
   properties for the inner schema — their metadata is NOT stripped before
   conversion."
  ([entry conv-fn]
   (entry->malli entry conv-fn {}))
  ([[k v] conv-fn entry-meta]
   (let [v-meta (some-> (meta v) not-empty)
         entry-props (or v-meta
                         (get entry-meta k)
                         (when-let [k2 (:k k)] (get entry-meta k2)))
         is-nested (and v-meta (or (map? v) (set? v)))
         v-to-convert (if is-nested
                        v
                        (if (instance? IObj v)
                          (with-meta v nil)
                          v))
         converted (conv-fn v-to-convert)]
     (if-let [optk (when (s/optional-key? k) (:k k))]
       (if is-nested
         [optk {:optional true} converted]
         (if entry-props
           [optk (merge {:optional true} entry-props) converted]
           [optk {:optional true} converted]))
       (if is-nested
         [k converted]
         (if entry-props
           [k entry-props converted]
           [k converted]))))))

(s/defn primitives->malli :- MObject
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
  [m :- MObject]
  (letfn [(walk [s depth]
            (cond
              ;; Not a vector or empty - leave unchanged
              (or (not (vector? s)) (empty? s))
              s

              ;; Single primitive at nested depth - unwrap
              (and (= 1 (count s))
                   (MPrimSet (first s))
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
              (MCollSet (first s))
              (into [(first s)] (map #(walk % (inc depth)) (rest s)))

              ;; Map-of or other schemas - process children
              :else
              (into [(first s)] (map #(walk % (inc depth)) (rest s)))))]

    (walk m 0)))

(s/defn data->malli :- MObject
  "Converts raw data to a Malli schema form with [:= val] constraints.

   {:id 99, :name \"Alice\"} -> [:map [:id [:= 99]] [:name [:= \"Alice\"]]]
   [1 2 3]                   -> [:tuple [:= 1] [:= 2] [:= 3]]
   #{:a :b}                   -> [:set {:min 2 :max 2} [:enum :a :b]]

   Useful for converting seed data into constraints for schema patching."
  [data :- SObject]
  (cond
    (map? data)
    (into [:map {:closed true}] (map (fn [[k v]] [k (data->malli v)]) data))

    (sequential? data)
    (into [:tuple] (map data->malli data))

    (set? data)
    (let [elems (seq data)
          n (count elems)]
      [:set {:min n :max n}
       (if (= 1 n) [:= (first elems)] (into [:enum] elems))])

    (nil? data)
    [:nil]

    :else
    [:= data]))
