(ns schemallic.unit.error.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.error.core :refer [raise]]))

(deftest raise-test
  (testing "three-arity raise includes code in context"
    (try
      (raise :test/code "msg" {} (Exception. "cause"))
      (is false "Expected exception")
      (catch Exception e
        (let [ex-data-map (ex-data e)]
          (is (= :test/code (:code ex-data-map)))
          (is (= "msg" (.getMessage e)))
          (is (instance? Exception (.getCause e)))))))

  (testing "two-arity raise includes code in context"
    (try
      (raise :test/code "msg" {:custom "data"})
      (catch Exception e
        (is (= :test/code (-> e ex-data :code))))))

  (testing "one-arity raise includes code in context"
    (try
      (raise :test/code "msg")
      (catch Exception e
        (is (= :test/code (-> e ex-data :code)))))))
