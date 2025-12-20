(ns schemallic.helpers.schema-flag-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.schema-flag :refer [apply-flag]]))

(deftest apply-flag-test
  (testing "Adds :closed true when marked closed"
    (is (= (apply-flag [:map {:description "A test map"} [:bar :int]] :closed? true)
           [:map {:description "A test map" :closed true} [:bar :int]]))
    (is (= (apply-flag [:map [:bar :int]] :closed? true)
           [:map {:closed true} [:bar :int]])))

  (testing "Adds :closed false when marked explicitly open"
    (is (= (apply-flag [:map {:description "A test map"} [:bar :int]] :open? true)
           [:map {:description "A test map" :closed false} [:bar :int]]))
    (is (= (apply-flag [:map [:bar :int]] :open? true)
           [:map {:closed false} [:bar :int]])))

  (testing "Leaves map unchanged when no metadata (default open)"
    (is (= (apply-flag [:map [:bar :int]])
           [:map [:bar :int]]))
    (is (= (apply-flag [:map {:description "Info"} [:bar :int]])
           [:map {:description "Info"} [:bar :int]])))

  (testing "Leaves non-map schemas unchanged"
    (is (= (apply-flag [:vector :int])
           [:vector :int]))
    (is (= (apply-flag :some-keyword)
           :some-keyword))))