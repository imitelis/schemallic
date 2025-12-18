(ns schemallic.predicates.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.predicates.malli :refer [literal-collection?
                                        literal-value?
                                        malli-schema?]])
  (:import [java.util Date]))

(deftest literal-value?-test
  (testing "Detects basic literal values"
    (is (literal-value? "hello"))
    (is (literal-value? 42))
    (is (literal-value? 3.14))
    (is (literal-value? true))
    (is (literal-value? false))
    (is (literal-value? :keyword))
    (is (literal-value? 'symbol))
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
    (is (not (literal-value? (Date.))))
    (is (not (literal-value? (Object.))))))

(deftest literal-collection?-test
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

(deftest malli-schema?-test
  (testing "Detects symbols starting with 'm/' as Malli schemas"
    (is (malli-schema? 'm/int))
    (is (malli-schema? 'm/str)))

  (testing "Detects symbols containing 'malli' as Malli schemas"
    (is (malli-schema? 'my-malli-schema))
    (is (malli-schema? 'user.malli.type)))

  (testing "Returns false for symbols that are not Malli schemas"
    (is (not (malli-schema? 'not-a-schema)))
    (is (not (malli-schema? 'foo/bar))))

  (testing "Returns false for non-symbol values"
    (is (not (malli-schema? 42)))
    (is (not (malli-schema? "m/string")))
    (is (not (malli-schema? {:a 1})))))