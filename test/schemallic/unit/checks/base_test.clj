(ns schemallic.unit.checks.base-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.checks.base :refer [atomic-value? destructuring-form?
                                   literal-collection? literal-value?]]
   [schemallic.core :as s])
  (:import
   [java.util Date UUID]))

(deftest atomic-value?-test
  (testing "strings are atomic"
    (is (atomic-value? "hello")))

  (testing "numbers are atomic"
    (is (atomic-value? 42))
    (is (atomic-value? 3.14))
    (is (atomic-value? 0N)))

  (testing "booleans are atomic"
    (is (atomic-value? true))
    (is (atomic-value? false)))

  (testing "keywords and symbols are atomic"
    (is (atomic-value? :kw))
    (is (atomic-value? 'sym)))

  (testing "UUID and inst are atomic"
    (is (atomic-value? (UUID/randomUUID)))
    (is (atomic-value? (Date.))))

  (testing "nil is atomic"
    (is (atomic-value? nil)))

  (testing "collections that are not atomic return false"
    (is (not (atomic-value? [1 2 3])))
    (is (not (atomic-value? '(1 2 3))))
    (is (not (atomic-value? #{1 2 3})))
    (is (not (atomic-value? {:a 1})))))

(deftest destructuring-form?-test
  (testing "map forms are destructuring"
    (is (destructuring-form? '{:keys [a b]}))
    (is (destructuring-form? '{:keys [name age] :as user}))
    (is (destructuring-form? '{:as m}))
    (is (destructuring-form? {})))

  (testing "vector forms are destructuring"
    (is (destructuring-form? '[x y z]))
    (is (destructuring-form? '[[a b] [c d]]))
    (is (destructuring-form? [])))

  (testing "non-destructuring forms"
    (is (not (destructuring-form? 'x)))
    (is (not (destructuring-form? "string")))
    (is (not (destructuring-form? 42)))
    (is (not (destructuring-form? :keyword)))
    (is (not (destructuring-form? nil)))
    (is (not (destructuring-form? '(list))))))

(deftest literal-value?-test
  (testing "Detects basic literal values"
    (is (literal-value? "hello"))
    (is (literal-value? 42))
    (is (literal-value? 3.14))
    (is (literal-value? true))
    (is (literal-value? false))
    (is (literal-value? :keyword))
    (is (literal-value? 'symbol))
    (is (literal-value? (Date.)))
    (is (literal-value? nil)))

  (testing "Detects collections of literals"
    (is (literal-value? [1 2 3]))
    (is (literal-value? {:a 1 :b 2}))
    (is (literal-value? '(:x :y :z))))

  (testing "Detects nested literal collections"
    (is (literal-value? [[1 2] {:a 3}]))
    (is (literal-value? {:nested [1 {:k :v}]})))

  (testing "Rejects Malli schema objects"
    (is (not (literal-value? (m/schema [:map [:a int?]]))))
    (is (not (literal-value? [{:a (m/schema [:map [:x int?]])}]))))

  (testing "Rejects non-literal, non-schema objects"
    (is (not (literal-value? (Object.))))))

(deftest literal-collection?-test
  (testing "simple literal collections"
    (is (true? (literal-collection? [1 2 3])))
    (is (true? (literal-collection? {:a 1 :b 2})))
    (is (true? (literal-collection? #{:a :b})))
    (is (true? (literal-collection? '(foo bar))))
    (is (true? (literal-collection? #{:x #inst "2020"}))))

  (testing "nested literal collections"
    (is (true? (literal-collection?
                {:a [1 2 {:b #{:x}}]}))))

  (testing "non-literal values inside"
    (is (false? (literal-collection? [1 (atom 2)])))
    (is (false? (literal-collection? {:a (fn [] 1)}))))

  (testing "schema objects inside should be rejected"
    (is (false? (literal-collection? [(s/eq s/Num)])))
    (is (false? (literal-collection? {:x s/Str})))
    (is (false? (literal-collection? {:x s/Str :y {:z (s/maybe s/Symbol)}})))
    (is (false? (literal-collection? {:a [1 2 (s/eq s/Keyword)]})))
    (is (false? (literal-collection? {:a [1 2 (s/eq s/Keyword)] :y #{:x s/Bool}})))))
