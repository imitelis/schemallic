(ns schemallic.unit.internals.def-macro.meta-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.meta :refer [apply-meta]]))

(deftest apply-meta-closed-test
  (testing "closed meta adds {:closed true} to :map options"
    (is (= [:map {:closed true} [:a :int] [:b :string]]
           (apply-meta {:closed true} [:map [:a :int] [:b :string]]))))

  (testing "open meta adds {:closed false}"
    (is (= [:map {:closed false} [:x :int]]
           (apply-meta {:open true} [:map [:x :int]]))))

  (testing "open meta coexists with other props"
    (is (= [:map {:title "Foo" :closed false} [:x :int]]
           (apply-meta {:title "Foo" :open true} [:map [:x :int]])))))

(deftest apply-meta-arbitrary-test
  (testing "arbitrary metadata flows through as map properties"
    (is (= [:map {:author "me"} [:x :int]]
           (apply-meta {:doc "A user" :author "me"} [:map [:x :int]]))))

  (testing "nested values in metadata preserved"
    (is (= [:map {:examples [{:id 1}] :version "2"} [:x :int]]
           (apply-meta {:examples [{:id 1}] :version "2"} [:map [:x :int]]))))

  (testing "schemallic/entry-meta stripped from properties"
    (is (= [:map [:x :int]]
           (apply-meta {:doc "User" :schemallic/entry-meta {:x {:required true}}} [:map [:x :int]])))))

(deftest apply-meta-doc-stripping-test
  (testing ":doc stripped from Malli form — belongs on var metadata only"
    (is (= [:map {:closed true} [:x :int]]
           (apply-meta {:doc "User schema" :closed true} [:map [:x :int]]))))

  (testing ":doc stripped, other props preserved"
    (is (= [:map {:version "1.0" :author "team"} [:x :int]]
           (apply-meta {:doc "desc" :version "1.0" :author "team"} [:map [:x :int]]))))

  (testing "only :doc — metadata becomes empty, schema unchanged"
    (is (= [:map [:x :int]]
           (apply-meta {:doc "only doc"} [:map [:x :int]])))))

(deftest apply-meta-existing-options-test
  (testing "metadata merged with existing :map options (metadata wins)"
    (is (= [:map {:title "Meta" :closed true} [:x :int]]
           (apply-meta {:title "Meta"} [:map {:closed true} [:x :int]]))))

  (testing "no double-nested opts when both sides have options"
    (is (= [:map {:a 1 :b 2} [:x :int]]
           (apply-meta {:b 2} [:map {:a 1} [:x :int]])))))

(deftest apply-meta-noop-test
  (testing "nil metadata returns schema unchanged"
    (is (= [:map [:x :int]] (apply-meta nil [:map [:x :int]]))))

  (testing "empty metadata returns schema unchanged"
    (is (= [:map [:x :int]] (apply-meta {} [:map [:x :int]]))))

  (testing "non-map schemas unchanged even with metadata"
    (is (= [:vector :int] (apply-meta {:closed true} [:vector :int]))))

  (testing "non-vector schemas unchanged"
    (is (= 'not-a-map (apply-meta {:closed true} 'not-a-map)))))
