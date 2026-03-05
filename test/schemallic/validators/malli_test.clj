(ns schemallic.validators.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.validators.malli :refer [literal-collection?
                                        literal-value?
                                        malli-symbol?]])
  (:import
   [java.util Date]))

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

(deftest malli-symbol?-test
  (testing "Detects symbols starting with 'm/' as Malli schemas"
    (is (malli-symbol? 'm/int))
    (is (malli-symbol? 'm/str)))

  (testing "Detects symbols containing 'malli' as Malli schemas"
    (is (malli-symbol? 'my-malli-schema))
    (is (malli-symbol? 'user.malli.type)))

  (testing "Returns false for symbols that are not Malli schemas"
    (is (not (malli-symbol? 'not-a-schema)))
    (is (not (malli-symbol? 'foo/bar))))

  (testing "Returns false for non-symbol values"
    (is (not (malli-symbol? 42)))
    (is (not (malli-symbol? "m/string")))
    (is (not (malli-symbol? {:a 1})))))