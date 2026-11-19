(ns schemallic.unit.error.trail-test
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.error.trail :refer [*trail-original-form*
                                   *trail-path*
                                   *trail-stage*
                                   raise-trail-error
                                   with-trail-context]]))

(deftest with-trail-context-test
  (testing "extends conversion path with path segment"
    (binding [*trail-path* [:root]]
      (let [result (with-trail-context :child (conj *trail-path* :child))]
        (is (= [:root :child] result)))))

  (testing "returns body value"
    (is (= 42 (with-trail-context :x 42)))))

(deftest raise-trail-error-test
  (testing "throws ex-info with rich context"
    (binding [*trail-stage* :dispatch]
      (try
        (raise-trail-error :test/code "test message" {:schema s/Int})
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
    (binding [*trail-stage* :handler
              *trail-path* [:map :age]]
      (try
        (raise-trail-error :test/code "msg" {:schema s/Str})
        (catch Exception e
          (let [ex-data-map (ex-data e)]
            (is (= :handler (:stage ex-data-map)))
            (is (= [:map :age] (:path ex-data-map)))
            (is (= java.lang.Class (:schema-type ex-data-map)))
            (is (str/starts-with? (:schema-class ex-data-map) "class "))))))))

(deftest raise-trail-error-ex-data-test
  (testing "includes original form, cause, explicit type, and schema class"
    (let [cause (ex-info "cause" {})]
      (binding [*trail-original-form* '(def User :- {:id s/Int} {})
                *trail-stage* :transform
                *trail-path* [:map :id]]
        (try
          (raise-trail-error :test/code "msg"
                             {:schema s/Int
                              :explicit-type :custom/type
                              :cause cause})
          (is false "Expected exception")
          (catch Exception e
            (let [data (ex-data e)]
              (is (= '(def User :- {:id s/Int} {}) (:original-form data)))
              (is (= :custom/type (:type data)))
              (is (= :custom/type (:schema-type data)))
              (is (= ":custom/type" (:schema-class data)))
              (is (identical? cause (.getCause e))))))))))

(deftest raise-trail-error-binding-restoration-test
  (testing "dynamic bindings are restored after an exception"
    (let [original-form *trail-original-form*
          stage *trail-stage*
          path *trail-path*]
      (try
        (binding [*trail-original-form* :changed
                  *trail-stage* :dispatch
                  *trail-path* [:changed]]
          (raise-trail-error :test/code "msg" {:schema s/Int}))
        (catch Exception _))
      (is (= original-form *trail-original-form*))
      (is (= stage *trail-stage*))
      (is (= path *trail-path*)))))

(deftest dynamic-vars-test
  (testing "*trail-path* defaults to empty vector"
    (is (= [] (binding [] *trail-path*))))

  (testing "*trail-original-form* defaults to nil"
    (is (nil? (binding [] *trail-original-form*))))

  (testing "*trail-stage* defaults to :unknown"
    (is (= :unknown (binding [] *trail-stage*)))))