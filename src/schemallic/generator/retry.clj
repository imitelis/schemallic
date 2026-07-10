(ns schemallic.generator.retry
  "Retry logic for Malli generators. Such-that constraints depend on random
   sampling and can fail nondeterministically even when the schema is
   structurally generatable. This namespace provides a retry wrapper."
  (:require
   [clojure.test.check.generators :refer [generate]]))

(defn retry-generate
  "Calls `(generate gen)` repeatedly until it succeeds.
   Only retries on `:malli.generator/such-that-failure` -- any other
   exception propagates immediately. Malli's such-that already retries
   internally (default 100 attempts), so each outer pass represents
   a fresh batch of such-that attempts. This guarantees eventual
   success for any schema that has a non-zero probability of
   generating a valid value."
  [gen]
  (loop []
    (let [result (try
                   (generate gen)
                   (catch Exception e
                     (if (= :malli.generator/such-that-failure
                            (:type (ex-data e)))
                       ::retry
                       (throw e))))]
      (if (= ::retry result)
        (recur)
        result))))
