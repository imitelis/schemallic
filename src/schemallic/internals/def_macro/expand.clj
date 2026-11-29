(ns ^:no-doc schemallic.internals.def-macro.expand
  "Def-macro expansion: emit the runtime code for each `def` shape.

   Produces quoted forms for validated vars, schema definitions, and
   regular defs, wiring the parse/meta/error/protocol pieces together."
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.converter.protocol]
   [schemallic.error.core :refer [raise]]
   [schemallic.internals.def-macro.error :refer [format-validation-error]]
   [schemallic.internals.def-macro.meta :refer [apply-meta]]
   [schemallic.internals.def-macro.protocol :refer [store-schema]]
   [schemallic.props.meta :refer [meta-noise-keys]]
   [schemallic.types.registry :as registry]
   [schemallic.types.schema :refer [SObject]])
  (:import
   [clojure.lang IObj ISeq]))

(s/defn validated-var-expansion :- ISeq
  "Generate expansion for validated variable case:
   `(def name :- schema value)` or `(def name :- schema \"docstring\" value)`."
  ([sym :- s/Symbol
    schema :- SObject
    value :- SObject]
   (validated-var-expansion sym schema nil value))
  ([sym :- s/Symbol
    schema :- SObject
    docstring :- s/Str
    value :- SObject]
   `(let [schema# ~schema
          value# ~value
          malli-schema# (schemallic.converter.protocol/convert schema#)]

      ;; Validate the value against the schema
      (when-not (m/validate malli-schema# value# {:registry registry/default-malli-registry})
        (let [explanation# (m/explain malli-schema# value# {:registry registry/default-malli-registry})
              err-msg# (format-validation-error '~sym schema# value# explanation#)]
          (raise :def-macro/value-validation
                 err-msg#
                 {:variable-name '~sym
                  :expected-schema schema#
                  :actual-value value#
                  :validation-explanation explanation#})))

      ;; Create the validated def with optional docstring.
      ;; vary-meta preserves reader metadata (e.g. ^{:author "team"})
      ;; already on the symbol while adding schemallic-specific entries.
      (def ~(-> sym
                (vary-meta merge {:schemallic/var true
                                  :schemallic/schema `(quote ~schema)})
                (cond-> docstring (vary-meta assoc :doc docstring)))
        ~@(when docstring [docstring])
        ~value))))

(s/defn extract-entry-metadata :- s/Any
  "Extract `^{}` entry-level metadata from map entry values at MACRO TIME.

   Reader metadata on leaf symbols (like `^{:required true} s/Str`) is lost once
   the symbol resolves to its runtime value (e.g. `java.lang.String`) because
   `Class` objects don't implement `IObj`. We extract the metadata here while the
   original symbol forms are still available, then embed it in the map's own
   `^{}` under `:schemallic/entry-meta`, which survives eval since maps are `IObj`.

   At conversion time, `handle-map*` reads `:schemallic/entry-meta` from the map's
   metadata and passes it to `entry->malli`, which uses it as a fallback when
   `(meta v)` returns `nil` for non-`IObj` values.

   Recursion: nested maps, vectors, and sets are processed recursively so `^{}`
   on their leaf values is captured too. A nested map's own container metadata
   (e.g. `^{:closed true}`) is preserved -- `apply-meta` reads it at conversion --
   but vector/set container metadata (e.g. `^{:min-count 1}`) is consumed as
   entry-meta by the enclosing key. Vector/set element maps keep their own
   metadata, so `handle-map*` can read their entry-meta.

   Element-level `^{}` on non-map values inside vectors/sets (e.g.
   `[^{:gt 0} s/Int]`) is stripped from each element and stored positionally on
   the container under `:schemallic/element-meta`. This survives eval (containers
   are `IObj`) and `handle-vector*`/`handle-set*` apply it per element at conversion."
  [form :- s/Any]
  (cond
    (map? form)
    (let [form-meta (meta form)
          [clean-map entry-meta]
          (reduce-kv
           (fn [[acc-map acc-meta] k v]
             (if (map? v)
               ;; nested map keeps its own metadata; recurse into its entries
               [(assoc acc-map k (extract-entry-metadata v)) acc-meta]
               (if-let [m (not-empty (apply dissoc (meta v) meta-noise-keys))]
                 ;; non-map container or leaf: strip ^{} and stash in entry-meta
                 [(assoc acc-map k (extract-entry-metadata (with-meta v nil)))
                  (assoc acc-meta k m)]
                 [(assoc acc-map k (extract-entry-metadata v)) acc-meta])))
           [{} {}]
           form)
          merged-meta (cond-> form-meta
                        (seq entry-meta) (assoc :schemallic/entry-meta entry-meta))]
      (if (seq merged-meta)
        (with-meta clean-map merged-meta)
        clean-map))

    ;; vector/set: recurse into elements. Element maps keep their own metadata;
    ;; non-map elements are stripped of ^{} and collected positionally as
    ;; :schemallic/element-meta on the container (nil keeps index alignment).
    (or (vector? form) (set? form))
    (let [[clean-coll element-meta]
          (reduce
           (fn [[acc em] element]
             (if (map? element)
               [(conj acc (extract-entry-metadata element)) (conj em nil)]
               (let [m (not-empty (apply dissoc (meta element) meta-noise-keys))
                     cleaned (extract-entry-metadata
                              (if (instance? IObj element)
                                (with-meta element nil)
                                element))]
                 [(conj acc cleaned) (conj em m)])))
           [[] []]
           form)
          result (into (empty form) clean-coll)]
      (if (some some? element-meta)
        (with-meta result {:schemallic/element-meta element-meta})
        result))

    :else
    form))

(s/defn schema-def-expansion :- ISeq
  "Generate expansion for schema definition case:
   `(def name schema)` or `(def name \"docstring\" schema)`.

   Pipeline:
   1. `extract-entry-metadata` -- saves `^{}` from leaf symbols into
      `:schemallic/entry-meta` (they'd vanish once resolved to `Class` objects)
   2. `store-schema` -- resolves symbol refs, converts Schema -> Malli via
      `schema->malli`/`handle-map*`, and registers the result in `default-registry`.

      **Note:** `resolve-schema` uses postwalk which strips reader metadata from
      the resolved form. Map conversion still adds `{:closed true}`, and
      `apply-meta` merges recognized props onto that form.
   3. `apply-meta` -- re-applies whatever `^{}` was on the original schema value
      back onto the Malli form as map properties.

   Schema-level `^{}` is accessible via `(meta s)` at runtime since maps are `IObj`.
   Entry-level `^{}` on leaf symbols is handled by `extract-entry-metadata` above.
   Var metadata comes from `alter-meta!` below, not from the `def` form itself."
  ([sym :- s/Symbol
    schema :- SObject]
   (schema-def-expansion sym nil schema))
  ([sym :- s/Symbol
    docstring :- (s/maybe s/Str)
    schema :- SObject]
   ;; step 1: save ^{} from leaf symbols before they resolve to Classes
   (let [cleaned (extract-entry-metadata schema)
          ;; keep a quoted copy of the original form for var metadata AND error context
         cleaned-for-quote (if (and docstring (instance? clojure.lang.IObj cleaned))
                             (vary-meta cleaned dissoc :doc)
                             cleaned)
         original-form (if (instance? clojure.lang.IObj cleaned-for-quote)
                         `(quote ~(with-meta cleaned-for-quote nil))
                         `(quote ~cleaned-for-quote))
          ;; no longer attach to schema metadata to avoid leakage
         schema-with-orig cleaned
         lit original-form]
     `(let [schema-val# ~(if docstring
                           `(vary-meta ~schema-with-orig assoc :doc ~docstring)
                           schema-with-orig)]
         ;; Bind the var BEFORE store-schema so recursive schemas (s/recursive #'Name)
         ;; can deref themselves while their body is being converted.
        (def ~sym schema-val#)
        (binding [schemallic.error.trail/*trail-original-form* ~original-form]
          ;; step 2: capture metadata BEFORE store-schema strips it
          (let [schema-meta# (meta schema-val#)
                ;; store-schema calls resolve-schema first (postwalk strips metadata),
                ;; then schema->malli turns the Schema object into a bare Malli vector.
                raw-schema# (store-schema '~sym schema-val#)
                ;; step 3: re-apply metadata as Malli map properties
                result# (apply-meta schema-meta# raw-schema#)]
             ;; reflect :doc from schema metadata onto the var for tooling
            (alter-meta! #'~sym merge
                         (cond-> {:schemallic/schema ~lit
                                  :schemallic/malli result#}
                           (some? (:doc schema-meta#)) (assoc :doc (:doc schema-meta#))))

            result#))))))

(s/defn regular-def-expansion :- ISeq
  "Generate expansion for regular def:
   `(def name value)` or `(def name \"docstring\" value)`."
  ([sym :- s/Symbol
    value :- SObject]
   (regular-def-expansion sym nil value))
  ([sym :- s/Symbol
    docstring :- s/Str
    value :- SObject]
   `(def ~(cond-> sym
            ;; If a docstring is provided, attach it to the var metadata
            docstring (with-meta (assoc (meta sym) :doc docstring)))

      ;; When present, emit the docstring in the def form to preserve standard semantics
      ~@(when docstring [docstring])
      ~value)))
