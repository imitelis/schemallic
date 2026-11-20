(ns schemallic.integration.schemallic.core.core-fn-macro-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core]
   [schemallic.core :as s :refer [=>]]
   [schemallic.fixtures.fn-schemas.core :refer [multi-arity-sample
                                                single-arity-sample]]
   [schemallic.integration.schemallic.aux.core :refer [apply-input
                                                       eval-in-test
                                                       rejects-input?]]
   [schemallic.types.registry :as registry]))

(defn- check-fn-schema
  [[label schema expected valid-fn valid-input expected-output invalid-non-fn invalid-input]]
  (testing label
    (testing "expands to the expected Malli form"
      (is (= expected (m/form schema))
          (str label " should expand to " (pr-str expected))))
    (testing "is a valid Malli schema"
      (is (= expected (m/form (m/schema schema)))
          (str label " should compile to " (pr-str expected))))
    (testing "accepts the valid function"
      (is (m/validate schema valid-fn {:registry registry/default-malli-registry})
          (str label " function should pass its => schema")))
    (testing "valid input produces expected output"
      (is (= expected-output (apply-input valid-fn valid-input))
          (str label " output mismatch")))
    (testing "rejects non-functions"
      (is (not (m/validate schema invalid-non-fn {:registry registry/default-malli-registry}))
          (str label " should reject " (pr-str invalid-non-fn))))
    (testing "rejects invalid input"
      (is (rejects-input? valid-fn invalid-input)
          (str label " should reject input " (pr-str invalid-input))))))

(deftest core-fn-macro-single-arity-expansion-and-validation-test
  (testing "Direct => single-arity calls expand, validate, and run as expected"
    (is (seq @single-arity-sample)
        "single-arity sample should not be empty")
    (doseq [row @single-arity-sample]
      (check-fn-schema row))))

(deftest core-fn-macro-multi-arity-function-schema-test
  (testing "Direct => multi-arity calls behave like single-arity calls as :function schemas"
    (doseq [[label schema :as row] @multi-arity-sample]
      (check-fn-schema row)
      (testing label
        (is (= :function (first (m/form schema)))
            (str label " should be a :function schema"))))))

(deftest core-fn-macro-composite-type-form-test
  (testing "Composite schema types convert to nested Malli forms"
    (is (= [:-> [:map {:closed true} [:id :int]] :string]
           (m/form (=> s/Str {:id s/Int})))
        "map argument should convert to a closed :map form")
    (is (= [:-> [:vector :int] :string]
           (m/form (=> s/Str [s/Int])))
        "vector argument should convert to a :vector form")))

(deftest core-fn-macro-duplicate-arity-rejection-test
  (testing "Arities sharing a parameter count are rejected by Malli"
    (is (= :malli.core/duplicate-arities
           (try
             (m/form
              (eval-in-test
               'schemallic.integration.schemallic.core.core-fn-macro-test
               '(schemallic.core/=> (=> schema.core/Str schema.core/Str)
                                    (=> schema.core/Bool schema.core/Str))))
             (catch clojure.lang.ExceptionInfo e
               (:type (ex-data e)))))
        "duplicate arity signatures should surface :malli.core/duplicate-arities")))
