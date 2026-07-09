(ns schemallic.converter.core
  (:require
   [schema.core :as s]
   [schemallic.converter.dispatch :refer [resolve-type]]
   [schemallic.converter.handlers :refer [handle-cond-pre* handle-conditional*
                                          handle-constrained* handle-enum*
                                          handle-eq* handle-fn* handle-map*
                                          handle-map-of* handle-maybe*
                                          handle-pred* handle-re*
                                          handle-set* handle-vector*]]
   [schemallic.internals.def-macro.meta :refer [apply-meta]]
   [schemallic.protocol :as p]
   [schemallic.transforms.malli :refer [literal->malli primitives->malli]]
   [schemallic.transforms.schema :refer [primitive->type]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]]))

(defmulti s->m
  "Converts Schema objects to their Malli equivalents using multimethod dispatch.
   Dispatch is determined by resolve-type which returns a keyword tag.

   Ordering principle: most specific / schema-wrapper types first (Predicate, Constrained),
   then optional wrappers (Maybe, Conditional), then bare functions & regexes,
   followed by collections (Set, Vector, Map), and finally literal fallbacks.
   This ensures wrapped or nested schemas are converted correctly before generic checks."
  resolve-type
  :default :fallback)

(defmethod s->m :malli [s] s)
(defmethod s->m :primitive [s] (primitive->type s))
(defmethod s->m :predicate [s] (handle-pred* s))
(defmethod s->m :cond-pre [s] (handle-cond-pre* s s->m))
(defmethod s->m :constrained [s] (handle-constrained* s s->m))
(defmethod s->m :eq [s] (handle-eq* s))
(defmethod s->m :enum [s] (handle-enum* s))
(defmethod s->m :maybe [s] (handle-maybe* s s->m))
(defmethod s->m :conditional [s] (handle-conditional* s s->m))
(defmethod s->m :fn [s] (handle-fn* s))
(defmethod s->m :re [s] (handle-re* s))
(defmethod s->m :set [s] (handle-set* s s->m))
(defmethod s->m :vector [s] (handle-vector* s s->m))
(defmethod s->m :map-of [s] (handle-map-of* s s->m))
(defmethod s->m :map [s] (apply-meta (meta s) (handle-map* s s->m)))
(defmethod s->m :fallback [s] (literal->malli s))

(s/defn schema->malli :- MObject
  "Converts a Schema object to its equivalent Malli schema representation.
   Wraps s->m with error handling for robust conversion."
  [s :- SObject]
  (try
    (s->m s)
    (catch Exception e
      (throw (ex-info (str "Schema conversion failed: " (.getMessage e))
                      {:schema s :type (type s)}
                      e)))))

(s/defn data->malli :- MObject
  "Converts raw data to a Malli schema form with [:= val] constraints.

   {:id 99, :name \"Alice\"} -> [:map [:id [:= 99]] [:name [:= \"Alice\"]]]
   [1 2 3]                   -> [:tuple [:= 1] [:= 2] [:= 3]]
   #{:a :b}                   -> [:set {:min 2 :max 2} [:enum :a :b]]

   Useful for converting seed data into constraints for schema patching."
  [data :- SObject]
  (cond
    ;; map        -> [:map [k constraint] ...], recurse into values
    (map? data)
    (into [:map {:closed true}] (map (fn [[k v]] [k (data->malli v)]) data))

    ;; sequential -> [:tuple constraint ...], one per element
    ;; covers vectors, lists, lazy seqs, and other seq types
    (sequential? data)
    (into [:tuple] (map data->malli data))

    ;; set        -> [:set {:min n :max n} [:enum vals...]]
    (set? data)
    (let [elems (seq data)
          n (count elems)]
      [:set {:min n :max n}
       (if (= 1 n) [:= (first elems)] (into [:enum] elems))])

    ;; nil        -> [:nil] (Malli rejects [:= nil])
    (nil? data)
    [:nil]

    ;; scalar     -> [:= val]
    :else
    [:= data]))

(def default-converter
  "Default SchemaConverter implementation wrapping the core conversion pipeline."
  (reify p/SchemaConverter
    (convert-schema [_ s]
      (schema->malli s))
    (wrap-primitives [_ m]
      (primitives->malli m))))

;; Register the default converter for use by internals
(reset! p/default-converter default-converter)
