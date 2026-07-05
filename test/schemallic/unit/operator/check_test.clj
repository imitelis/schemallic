(ns schemallic.unit.operator.check-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.operator.check :refer [check-not-nil]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest check-not-nil-test
  (testing "returns value when not nil"
    (is (= :foo (check-not-nil :foo :arg)))
    (is (= 42 (check-not-nil 42 :arg)))
    (is (= "hello" (check-not-nil "hello" :arg)))
    (is (= [] (check-not-nil [] :arg)))
    (is (= false (check-not-nil false :arg))))

  (testing "throws on nil"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil: :my-arg"
                          (check-not-nil nil :my-arg))))

  (testing "includes arg name in error message"
    (try
      (check-not-nil nil :custom-arg)
      (is false "Expected exception")
      (catch ExceptionInfo e
        (is (= :custom-arg (-> e ex-data :arg)))
        (is (nil? (-> e ex-data :given)))))))
