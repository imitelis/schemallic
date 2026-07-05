(ns schemallic.unit.generator.retry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [clojure.test.check.generators :as gen]
   [schemallic.generator.retry :refer [retry-generate]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest retry-generate-test
  (testing "succeeds on first try when no error"
    (let [g (gen/return 42)]
      (is (= 42 (retry-generate g)))))

  (testing "succeeds for a normal generator"
    (let [g (gen/vector gen/small-integer 2 5)]
      (is (vector? (retry-generate g)))))

  (testing "retries on such-that failure and eventually succeeds"
    (let [g (gen/such-that pos? gen/small-integer 5)]
      (is (pos? (retry-generate g)))))

  (testing "throws original exception for non-such-that errors"
    (let [g (gen/fmap (fn [_val] (throw (ex-info "some other error"
                                                 {:type :something-else})))
                      gen/small-integer)]
      (is (thrown-with-msg? ExceptionInfo
                            #"some other error"
                            (retry-generate g))))))
