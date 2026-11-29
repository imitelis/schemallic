(ns ^:no-doc schemallic.transforms.malli
  "Schema.core to Malli form conversion helpers.

   The low-level shape utilities used by the converter: entry/collection
   conversion (`branches->malli`, `entries->map`, `entry->malli`,
   `primitives->malli`), registry key derivation (`var->key`, `sym->key`), literal
   schemas (`literal->malli`), and seed-data constraints (`data->malli`).
   `coll->kind` classifies collection bases for generator hinting; `type->name`
   maps basic type keywords to human-readable descriptions for error messages."
  (:require
   [schema.core :as s]
   [schemallic.checks.base :refer [atomic-value? literal-collection?]]
   [schemallic.checks.malli :refer [string-base?]]
   [schemallic.error.core :refer [raise]]
   [schemallic.props.malli :refer [collection-types numeric-types]]
   [schemallic.types.malli :refer [MCollKind MCollSet MKind MLiteralMap MObject MPrimSet]]
   [schemallic.types.schema :refer [ConverterFn SLiteralMap SObject]])
  (:import
   [clojure.lang Var]))

(s/defn branches->malli :- MObject
  "Combines a sequence of Malli schema branches into a single schema.

   - If empty, returns `[:any]`.
   - If one element, returns that element directly.
   - Otherwise, wraps them in `[:or]`."
  [m :- MObject]
  (cond
    (empty? m) [:any]
    (= 1 (count m)) (first m)
    :else (into [:or] m)))

(s/defn entries->map :- {s/Any s/Any}
  "Convert a collection of `[key value]` pairs into a map."
  [entries :- s/Any]
  (into {} (map (fn [e] [(first e) (last e)]) entries)))

(s/defn form->primitive :- s/Any
  "Unwrap any single-element vector whose first element is a keyword
   (e.g. `[:int]` -> `:int`, `[:map]` -> `:map`). Leaves other forms unchanged."
  [m :- MObject]
  (if (and (vector? m) (= 1 (count m)) (keyword? (first m)))
    (first m)
    m))

(s/defn base->kind :- MKind
  "Classify a Malli base schema as `:numeric`, `:string`, `:collection`, or `:other`.
   Handles both bare keywords like `:int` and vector forms like `[:int {:min 18}]`."
  [base :- MObject]
  (let [tag (if (vector? base) (first base) base)]
    (cond
      (numeric-types tag)    :numeric
      (string-base? base)    :string
      (collection-types tag) :collection
      :else                  :other)))

(s/defn coll->kind :- (s/maybe MCollKind)
  "Finer-grained classification of a collection base schema: `:vec` for
   vector/list/sequential, `:set`, `:map` for map/map-of, or `:tuple`.
   Returns `nil` for non-collection bases. **Note:** a bare keyword like `:vector`
   classifies as `:vec` (no schema children to attach props to)."
  [m :- MObject]
  (let [tag (if (vector? m) (first m) m)]
    (cond
      (contains? #{:vector :list :sequential} tag) :vec
      (= :set tag)                                 :set
      (contains? #{:map :map-of} tag)              :map
      (= :tuple tag)                               :tuple
      :else                                        nil)))

(s/defn type->name :- (s/maybe s/Str)
  "Human-readable description for a basic Malli type keyword,
   e.g. `:int` -> `\"an integer\"`. Returns `nil` for non-basic keywords."
  [t :- s/Keyword]
  (case t
    :string  "a string"
    :int     "an integer"
    :number  "a number"
    :float   "a float"
    :double  "a double"
    :boolean "a boolean"
    :keyword "a keyword"
    :symbol  "a symbol"
    :uuid    "a UUID"
    :inst    "an instant"
    nil))

(s/defn var->key :- s/Keyword
  "Derives a namespace-qualified Malli registry keyword from a var,
   e.g. `(var->key #'Tree)` -> `:my.ns/Tree`."
  [v :- Var]
  (keyword (str (ns-name (:ns (meta v))) "/" (:name (meta v)))))

(s/defn sym->key :- s/Symbol
  "Namespace-qualify a symbol for registry storage, when possible.
   Returns the symbol unchanged when it is already qualified or `*ns*` is
   unavailable. Qualifying keys prevents silent collisions when two namespaces
   define the same schema name (e.g. `User`) with different shapes."
  [sym :- s/Symbol]
  (if (and (symbol? sym)
           (nil? (namespace sym))
           *ns*)
    (symbol (str *ns*) (name sym))
    sym))

(s/defn literal->malli :- MLiteralMap
  "Convert EDN scalar literals to Malli literal-equality schemas.

   Non-EDN values (files, collections, records, etc.) are rejected.
   Only simple immutable values allowed (string, number, boolean, keyword, symbol, uuid, nil).
   Pure literal collections are converted to equality predicates.

   Notes:
   - `nil` uses `[:nil]` instead of `[:= nil]` because Malli rejects the latter
   - Maps use `[:fn #(= % v)]` instead of `[:= v]` to avoid property confusion
     with Malli's map schema structure"
  [v :- SLiteralMap]
  (cond
    (nil? v) [:nil]

    (atomic-value? v) [:= v]

    (and (map? v) (literal-collection? v)) [:fn #(= % v)]

    (and (coll? v) (literal-collection? v)) [:= v]

    :else
    (raise :transform/not-literal "Not a pure literal value" {:value v :type (type v)})))

(s/defn entry->malli :- [s/Any]
  "Convert a single Schema map entry `[k v]` to its Malli representation.
   Produces `[:key type]`, `[:key props type]`, or `[:key {:optional true} ...]` depending on:
   - `is-nested`: map/set values preserve their own structure
   - `optional?`: `s/optional-key?` keys get `{:optional true}`
   - `has-props?`: entry-level metadata (from `^{}` or `entry-meta`) placed between key and type"
  ([entry :- [s/Any s/Any]
    f :- ConverterFn]
   (entry->malli entry f {}))
  ([[k v] :- [s/Any s/Any]
    f :- ConverterFn
    entry-meta :- (s/maybe {s/Keyword s/Any})]
   ;; requiring-resolve: transforms.props requires this ns (base->kind); a
   ;; direct require here would form a compile-time cycle.
   (let [extract-all-props (requiring-resolve 'schemallic.transforms.props/extract-all-props)
         merge-type-props (requiring-resolve 'schemallic.transforms.props/merge-type-props)
         {:keys [type-props entry-props v-to-convert is-nested]}
         (extract-all-props k v entry-meta)
         converted (f v-to-convert)
         type-node (if (seq type-props)
                     (merge-type-props converted type-props)
                     converted)
         optk (when (s/optional-key? k) (:k k))
         result-key (or optk k)
         optional? (some? optk)
         has-props? (seq entry-props)]
     (cond
        ;; nested map/set: preserve structure
       is-nested
       (if optional?
         [result-key {:optional true} type-node]
         [result-key type-node])

        ;; optional key with entry-level props
       (and optional? has-props?)
       [result-key (merge {:optional true} entry-props) type-node]

        ;; optional key, no props
       optional?
       [result-key {:optional true} type-node]

        ;; required key with entry-level props
       has-props?
       [result-key entry-props type-node]

        ;; plain required key
       :else
       [result-key type-node]))))

(s/defn primitives->malli :- MObject
  "Recursively unwrap single-element vectors of primitive keywords, except at the top-level.

   This function traverses Malli schemas and selectively unwraps primitive type vectors
   like `[:string]` to `:string` when appropriate, while preserving correct Malli syntax.

   Key behaviors:
   - Top-level schemas: Always preserved as-is (e.g., `[:string]` stays `[:string]`)
   - Map entries: `[:key [:string]]` becomes `[:key :string]`
   - Optional keys: `[:key {:optional true} [:string]]` becomes `[:key {:optional true} :string]`
   - Map-of schemas: Primitives kept as keywords (`:keyword`, `:string`, not `[:keyword]`, `[:string]`)
   - Collections: `[:vector [:string]]` becomes `[:vector :string]`
   - Nested structures: Recursively processed while maintaining context"
  [m :- MObject]
  (letfn [(walk [s depth]
            (cond
              ;; Not a vector or empty -- leave unchanged
              (or (not (vector? s)) (empty? s))
              s

              ;; Single primitive at nested depth -- unwrap [:string] to :string
              (and (= 1 (count s))
                   (MPrimSet (first s))
                   (pos? depth))
              (first s)

              ;; Map schema -- preserve props and process entries
              (= :map (first s))
              (let [props? (and (next s) (map? (second s)))
                    props (when props? (second s))
                    entries (if props? (nnext s) (next s))]
                (into (if props? [:map props] [:map])
                      (map (fn [entry]
                             (case (count entry)
                               2 [(first entry) (walk (second entry) (inc depth))]
                               3 [(first entry) (second entry) (walk (nth entry 2) (inc depth))]
                               entry))
                           entries)))

              ;; Collection schemas (:vector, :set) -- process children
              (MCollSet (first s))
              (into [(first s)] (map #(walk % (inc depth)) (rest s)))

              ;; Map-of or other schemas -- process children
              :else
              (into [(first s)] (map #(walk % (inc depth)) (rest s)))))]

    (walk m 0)))

(s/defn data->malli :- MObject
  "Converts raw data to a Malli schema form with `[:= val]` constraints.

   ```clojure
   {:id 99, :name \"Alice\"}
   -> [:map {:closed true} [:id [:= 99]] [:name [:= \"Alice\"]]]

   [1 2 3]
   -> [:tuple [:= 1] [:= 2] [:= 3]]

   #{:a :b}
   -> [:set {:min 2 :max 2} [:enum :a :b]]
   ```

   Useful for converting seed data into constraints for schema patching."
  [data :- SObject]
  (cond
    ;; {:id 99} -> [:map [:id [:= 99]]]
    (map? data)
    (into [:map {:closed true}] (map (fn [[k v]] [k (data->malli v)]) data))

    ;; [1 2] -> [:tuple [:= 1] [:= 2]]
    (sequential? data)
    (into [:tuple] (map data->malli data))

    ;; #{:a :b} -> [:set {:min 2 :max 2} [:enum :a :b]]
    (set? data)
    (let [elems (seq data)
          n (count elems)]
      [:set {:min n :max n}
       (if (= 1 n) [:= (first elems)] (into [:enum] elems))])

    ;; nil -> [:nil]
    (nil? data)
    [:nil]

    ;; literal -> [:= val]
    :else
    [:= data]))
