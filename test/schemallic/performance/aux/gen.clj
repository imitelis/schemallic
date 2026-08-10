(ns schemallic.performance.aux.gen 
  (:require
    [schemallic.converter.core :refer [schema->malli]]))

(defn recursive-schema?
  [schema]
  (let [form (try (schema->malli schema) (catch Exception _ nil))]
    (boolean
     (when (some? form)
       (letfn [(ref? [x]
                 (cond
                   (sequential? x) (or (some #(= :ref %) x) (some ref? x))
                   (map? x) (some ref? (vals x))
                   :else false))]
         (ref? form))))))
