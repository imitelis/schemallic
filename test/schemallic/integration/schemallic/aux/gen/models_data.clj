(ns schemallic.integration.schemallic.aux.gen.models-data
  (:require
   [schemallic.generator.core :refer [random-data]])
  (:import
   [clojure.lang ExceptionInfo]))

(defn generatable?
  [schema]
  (try
    (random-data schema)
    true
    (catch ExceptionInfo e
      (let [t (:type (ex-data e))]
        (when-not (#{:malli.generator/no-generator
                     :test-chuck-not-available}
                   t)
          (throw e))
        false))))
