(ns schemallic.unit.internals.def-macro.clopen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.meta :refer [apply-meta]]))

(deftest maybe-apply-clopen-behavior-preserved-test
  (testing "apply-meta handles closed/open the same way maybe-apply-clopen did"
    (is (= [:map {:closed true} [:a :int] [:b :string]]
           (apply-meta {:closed true} [:map [:a :int] [:b :string]])))
    (is (= [:map {:closed false} [:x :int]]
           (apply-meta {:open true} [:map [:x :int]])))
    (is (= [:map [:x :int]] (apply-meta nil [:map [:x :int]])))
    (is (= [:map [:x :int]] (apply-meta {} [:map [:x :int]])))
    (is (= [:vector :int] (apply-meta {:closed true} [:vector :int])))))
