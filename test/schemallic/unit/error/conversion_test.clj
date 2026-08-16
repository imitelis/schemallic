(ns schemallic.unit.error.conversion-test
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.error.conversion :refer [*conversion-original-form*
                                         *conversion-path*
                                         *conversion-stage*
                                         raise-conversion-error
                                         with-conversion-context]]))

(deftest with-conversion-context-test
  (testing "extends conversion path with path segment"
    (binding [*conversion-path* [:root]]
      (let [result (with-conversion-context :child (conj *conversion-path* :child))]
        (is (= [:root :child] result)))))

  (testing "returns body value"
    (is (= 42 (with-conversion-context :x 42))))

  (testing "body evaluated inside binding when body is a function call"
    (binding [*conversion-path* [:a]]
      (let [result (with-conversion-context :b
                     (conj *conversion-path* :b))]
        (is (= [:a :b] result))))))

(deftest raise-conversion-error-test
  (testing "throws ex-info with rich context"
    (binding [*conversion-stage* :dispatch]
      (try
        (raise-conversion-error :test/code "test message" {:schema s/Int})
        (is false "Expected exception")
        (catch Exception e
          (let [ex-data-map (ex-data e)]
            (is (= :test/code (:code ex-data-map)))
            (is (= "test message" (.getMessage e)))
            (is (= :dispatch (:stage ex-data-map)))
            (is (= [] (:path ex-data-map)))
            (is (instance? java.time.Instant (:timestamp ex-data-map)))
            (is (= schema.core.Predicate (:schema-type ex-data-map))))))))

  (testing "includes schema type and class"
    (binding [*conversion-stage* :handler
              *conversion-path* [:map :age]]
      (try
        (raise-conversion-error :test/code "msg" {:schema s/Str})
        (catch Exception e
          (let [ex-data-map (ex-data e)]
            (is (= :handler (:stage ex-data-map)))
            (is (= [:map :age] (:path ex-data-map)))
            (is (= java.lang.Class (:schema-type ex-data-map)))
            (is (str/starts-with? (:schema-class ex-data-map) "class "))))))))

(deftest dynamic-vars-test
  (testing "*conversion-path* defaults to empty vector"
    (is (= [] (binding [] *conversion-path*))))

  (testing "*conversion-original-form* defaults to nil"
    (is (nil? (binding [] *conversion-original-form*))))

  (testing "*conversion-stage* defaults to :unknown"
    (is (= :unknown (binding [] *conversion-stage*)))))