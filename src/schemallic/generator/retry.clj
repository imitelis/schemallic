(ns ^:no-doc schemallic.generator.retry
  "Retry logic for Malli generators. Such-that constraints depend on random
   sampling and can fail nondeterministically even when the schema is
   structurally generatable. This namespace provides a retry wrapper.

   Each attempt is a fresh batch of Malli's internal such-that tries (default 100).
   With 100 retries, that is up to 101 batches before giving up."
  (:require
   [clojure.test.check.generators :refer [generate]]
   [schema.core :as s]
   [schemallic.error.core :refer [raise]]))

(s/defn retry-generate :- s/Any
  "Calls `(generate gen)` repeatedly until it succeeds.
   Only retries on `:malli.generator/such-that-failure` -- any other
   exception propagates immediately.

   After the initial attempt plus `max-retries` retries fail, throws ExceptionInfo
   with :attempts, :max-retries, :error-type, and :last-exception-data. :attempts
   counts retries exhausted, not the initial batch. Default is 100 retries
   (up to 101 batches, or 10,100 internal such-that tries).

   If `rand-seed` is provided, each attempt draws from a deterministic
   seed (`rand-seed` + attempt), making success/failure reproducible
   across runs for a given schema and seed.

   Use `(retry-generate gen)` for the default limit, `(retry-generate gen 200)`
   for a custom limit, or `(retry-generate gen 200 42)` for a seeded run."
  ([gen :- s/Any]
   (retry-generate gen 100))
  ([gen :- s/Any
    max-retries :- s/Int]
   (retry-generate gen max-retries nil))
  ([gen :- s/Any
    max-retries :- s/Int
    rand-seed :- (s/maybe s/Int)]
   (loop [attempts 0]
     (let [result (try
                    {:value (if rand-seed
                              (generate gen 30 (+ rand-seed attempts))
                              (generate gen))}
                    (catch Exception e
                      (if (= :malli.generator/such-that-failure
                             (:type (ex-data e)))
                        {:error e}
                        (throw e))))]
       (if-let [error (:error result)]
         (if (>= attempts max-retries)
           (raise :generator/exhausted
                  (str "Failed to generate value after " max-retries
                       " retries. Schema may have zero or near-zero "
                       "probability of producing a valid value.")
                  {:max-retries max-retries
                   :attempts attempts
                   :error-type :generation-exhausted
                   :last-exception-data (ex-data error)})
           (recur (inc attempts)))
         (:value result))))))
