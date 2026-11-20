(ns schemallic.unit.generator.retry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [clojure.test.check.generators :as gen]
   [schemallic.generator.retry :refer [retry-generate]])
  (:import
   [clojure.lang ExceptionInfo]))

(def ^:private always-fail
  (gen/fmap (fn [_]
              (throw (ex-info "fail"
                              {:type :malli.generator/such-that-failure})))
            gen/small-integer))

(deftest retry-generate-test
  (testing "succeeds on first try when no error"
    (let [g (gen/return 42)]
      (is (= 42 (retry-generate g))))))

(deftest retry-generate-vector-test
  (testing "succeeds for a normal generator"
    (let [g (gen/vector gen/small-integer 2 5)]
      (is (vector? (retry-generate g))))))

(deftest retry-generate-such-that-test
  (testing "retries on such-that failure and eventually succeeds"
    (let [g (gen/such-that pos? gen/small-integer 100)]
      (is (pos? (retry-generate g))))))

(deftest retry-generate-other-error-test
  (testing "throws original exception for non-such-that errors"
    (let [g (gen/fmap (fn [_val] (throw (ex-info "some other error"
                                                 {:type :something-else})))
                      gen/small-integer)]
      (is (thrown-with-msg? ExceptionInfo
                            #"some other error"
                            (retry-generate g))))))

(deftest retry-generate-max-retries-test
  (testing "throws after max-retries exceeded"
    (is (thrown-with-msg? ExceptionInfo
                          #"Failed to generate value after"
                          (retry-generate always-fail 3)))))

(deftest retry-generate-error-type-test
  (testing "error includes :generation-exhausted type"
    (try
      (retry-generate always-fail 2)
      (is false "should have thrown")
      (catch ExceptionInfo e
        (is (= :generation-exhausted (:error-type (ex-data e))))
        (is (some? (ex-data e)))))))

(deftest retry-generate-exhaustion-data-test
  (testing "exhaustion reports the configured retry budget and last failure"
    (try
      (retry-generate always-fail 2 123)
      (is false "should have thrown")
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= :generator/exhausted (:code data)))
          (is (= 2 (:max-retries data)))
          (is (= 2 (:attempts data)))
          (is (= :generation-exhausted (:error-type data)))
          (is (= :malli.generator/such-that-failure
                 (:type (:last-exception-data data)))))))))

(deftest retry-generate-seed-test
  (testing "the same seed produces the same value"
    (let [g (gen/choose 0 100000)]
      (is (= (retry-generate g 2 42)
             (retry-generate g 2 42))))))
