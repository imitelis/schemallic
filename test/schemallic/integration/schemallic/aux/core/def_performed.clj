(ns schemallic.integration.schemallic.aux.core.def-performed
  (:require
   [schemallic.converter.core :refer [schema->malli]]))

(defn timed-schema->malli [schema]
  (let [start (System/nanoTime)
        _ (schema->malli schema)
        end   (System/nanoTime)]
    (/ (- end start) 1e6))) ;; convert ns -> ms
