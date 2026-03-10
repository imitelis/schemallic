(ns schemallic.unit.checks.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.malli :refer [malli-symbol?]]))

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
