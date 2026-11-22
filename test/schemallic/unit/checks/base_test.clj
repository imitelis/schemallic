(ns schemallic.unit.checks.base-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.checks.base :refer [atomic-value? destructuring-binding-name
                                   destructuring-form? literal-collection?
                                   literal-value?]]
   [schemallic.core :as s])
  (:import
   [java.util Date UUID]))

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

(deftest destructuring-binding-name-test
  (testing ":keys bindings"
    (is (= 'address
           (destructuring-binding-name '{:keys [address] address {:keys [street]}}
                                       :address))))

  (testing ":strs and :syms bindings"
    (is (= 'addr
           (destructuring-binding-name '{:strs [addr] addr {:keys [street]}}
                                       :addr)))
    (is (= 'addr
           (destructuring-binding-name '{:syms [addr] addr {:keys [street]}}
                                       :addr))))

  (testing "explicit bindings"
    (is (= '{:keys [street]}
           (destructuring-binding-name '{{:keys [street]} :address}
                                       :address)))
    (is (= 'addr
           (destructuring-binding-name '{addr "address"}
                                       :address)))))

(deftest destructuring-binding-name-edge-test
  (testing "non-map forms return nil"
    (is (nil? (destructuring-binding-name '[x y] :x)))
    (is (nil? (destructuring-binding-name nil :x)))
    (is (nil? (destructuring-binding-name 42 :x))))

  (testing "unmatched keys and special keys return nil"
    (is (nil? (destructuring-binding-name '{:keys [a]} :b)))
    (is (nil? (destructuring-binding-name '{:or {a 1}} :or)))
    (is (nil? (destructuring-binding-name '{:as result} :as)))))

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

  (testing "uUID and inst are atomic"
    (is (atomic-value? (UUID/randomUUID)))
    (is (atomic-value? (Date.))))

  (testing "nil is atomic"
    (is (atomic-value? nil)))

  (testing "collections that are not atomic return false"
    (is (not (atomic-value? [1 2 3])))
    (is (not (atomic-value? '(1 2 3))))
    (is (not (atomic-value? #{1 2 3})))
    (is (not (atomic-value? {:a 1})))))

(deftest literal-value-detection-test
  (testing "detects basic literal values"
    (is (literal-value? "hello"))
    (is (literal-value? 42))
    (is (literal-value? 3.14))
    (is (literal-value? true))
    (is (literal-value? false))
    (is (literal-value? :keyword))
    (is (literal-value? 'symbol))
    (is (literal-value? (Date.)))
    (is (literal-value? nil)))

  (testing "detects collections of literals"
    (is (literal-value? [1 2 3]))
    (is (literal-value? {:a 1 :b 2}))
    (is (literal-value? '(:x :y :z))))

  (testing "detects nested literal collections"
    (is (literal-value? [[1 2] {:a 3}]))
    (is (literal-value? {:nested [1 {:k :v}]})))

  (testing "rejects Malli schema objects"
    (is (not (literal-value? (m/schema [:map [:a int?]]))))
    (is (not (literal-value? [{:a (m/schema [:map [:x int?]])}]))))

  (testing "rejects non-literal, non-schema objects"
    (is (not (literal-value? (Object.))))))

(deftest literal-collection-detection-test
  (testing "simple literal collections"
    (is (literal-collection? [1 2 3]))
    (is (literal-collection? {:a 1 :b 2}))
    (is (literal-collection? #{:a :b}))
    (is (literal-collection? '(foo bar)))
    (is (literal-collection? #{:x #inst "2020"})))

  (testing "nested literal collections"
    (is (literal-collection?
         {:a [1 2 {:b #{:x}}]})))

  (testing "non-literal values inside"
    (is (not (literal-collection? [1 (atom 2)])))
    (is (not (literal-collection? {:a (fn [] 1)}))))

  (testing "schema objects inside should be rejected"
    (is (not (literal-collection? [(s/eq s/Num)])))
    (is (not (literal-collection? {:x s/Str})))
    (is (not (literal-collection? {:x s/Str :y {:z (s/maybe s/Symbol)}})))
    (is (not (literal-collection? {:a [1 2 (s/eq s/Keyword)]})))
    (is (not (literal-collection? {:a [1 2 (s/eq s/Keyword)] :y #{:x s/Bool}})))))

(deftest literal-value-empty-collections-test
  (testing "empty collections are literal values"
    (is (literal-value? []))
    (is (literal-value? {}))
    (is (literal-value? #{}))))

(deftest literal-collection-empty-collections-test
  (testing "empty collections are literal collections"
    (is (literal-collection? []))
    (is (literal-collection? {}))
    (is (literal-collection? #{}))))
