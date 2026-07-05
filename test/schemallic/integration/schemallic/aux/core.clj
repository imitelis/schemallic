(ns schemallic.integration.schemallic.aux.core
  (:require
   [schemallic.converter.core :refer [schema->malli]]))

(defn map-schema? [schema]
  (and (vector? schema) (= (first schema) :map)))

(defn closed? [schema]
  (when (map-schema? schema)
    (let [opts (second schema)]
      (boolean (and (map? opts) (:closed opts))))))

(defn force-closed [schema]
  (if (map-schema? schema)
    (let [opts (if (map? (second schema)) (second schema) {})
          entries (if (map? (second schema)) (drop 2 schema) (drop 1 schema))]
      (into [:map (assoc opts :closed true)] entries))
    schema))

(defn force-open [schema]
  (if (and (map-schema? schema) (map? (second schema)))
    (let [opts (dissoc (second schema) :closed)
          entries (drop 2 schema)]
      (into (if (empty? opts) [:map] [:map opts]) entries))
    schema))

(defn timed-schema->malli [schema]
  (let [start (System/nanoTime)
        _result (schema->malli schema)
        end   (System/nanoTime)]
    (/ (- end start) 1e6))) ;; convert ns -> ms
