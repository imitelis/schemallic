(ns schemallic.generator.retry
  "Retry logic for Malli generators. Such-that constraints depend on random
   sampling and can fail nondeterministically even when the schema is
   structurally generatable. This namespace provides a retry wrapper.

   Each outer retry represents a fresh batch of Malli's internal such-that
   attempts (default 100). A maximum retry limit prevents infinite loops
   on schemas with zero or near-zero probability."
  (:require
   [clojure.test.check.generators :refer [generate]]))

(def default-max-retries
  "Maximum number of outer retry batches before giving up.
   Each batch runs Malli's internal 100 such-that attempts, so this
   effectively allows 100 * max-retries total generation attempts."
  100)

(defn retry-generate
  "Calls `(generate gen)` repeatedly until it succeeds.
   Only retries on `:malli.generator/such-that-failure` -- any other
   exception propagates immediately.

   After `max-retries` consecutive failures, throws ExceptionInfo with
   the number of attempts and the last exception data. Default is 100
   retries (effectively 10,000 total generation attempts since Malli's
   such-that retries 100 times internally per batch).

   Use `(retry-generate gen)` for the default limit, or
   `(retry-generate gen 200)` for a custom limit."
  ([gen]
   (retry-generate gen default-max-retries))
  ([gen max-retries]
   (loop [attempts 0]
     (let [result (try
                    (generate gen)
                    (catch Exception e
                      (if (= :malli.generator/such-that-failure
                             (:type (ex-data e)))
                        ::retry
                        (throw e))))]
       (if (= ::retry result)
         (if (>= attempts max-retries)
           (throw (ex-info (str "Failed to generate value after " max-retries
                                " retries. Schema may have zero or near-zero "
                                "probability of producing a valid value.")
                           {:max-retries max-retries
                            :attempts attempts
                            :error-type :generation-exhausted}))
           (recur (inc attempts)))
         result)))))
