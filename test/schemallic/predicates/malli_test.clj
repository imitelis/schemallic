(ns schemallic.predicates.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.predicates.malli :refer [literal-collection?]]))

(deftest test-literal-collection?
  (testing "simple literal collections"
    (is (true? (literal-collection? [1 2 3])))
    (is (true? (literal-collection? {:a 1 :b 2})))
    (is (true? (literal-collection? #{:a :b})))
    (is (true? (literal-collection? '(foo bar)))))

  (testing "nested literal collections"
    (is (true? (literal-collection?
                {:a [1 2 {:b #{:x}}]}))))

  (testing "non-literal values inside"
    (is (false? (literal-collection? [1 (atom 2)])))
    (is (false? (literal-collection? {:a (fn [] 1)})))
    (is (false? (literal-collection? #{:x #inst "2020"}))))

  (testing "schema objects inside should be rejected"
    (is (false? (literal-collection? [(s/eq s/Num)])))
    (is (false? (literal-collection? {:x s/Str})))
    (is (false? (literal-collection? {:x s/Str :y {:z (s/maybe s/Symbol)}})))
    (is (false? (literal-collection? {:a [1 2 (s/eq s/Keyword)]})))
    (is (false? (literal-collection? {:a [1 2 (s/eq s/Keyword)] :y #{:x s/Bool}})))))