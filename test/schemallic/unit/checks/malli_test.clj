(ns schemallic.unit.checks.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.malli :refer [malli-closed? malli-has-fn? malli-symbol?
                                    malli-valid?]]))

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

(deftest malli-valid?-test
  (testing "valid schemas"
    (is (malli-valid? :string))
    (is (malli-valid? [:map [:name :string]]))
    (is (malli-valid? [:vector :int]))
    (is (malli-valid? [:enum "a" "b" "c"])))

  (testing "invalid schemas"
    (is (not (malli-valid? [:invalid-type])))
    (is (not (malli-valid? [:map [:name]])))
    (is (not (malli-valid? "not-a-schema")))))

(deftest malli-closed?-test
  (testing "closed map schemas"
    (is (malli-closed? [:map {:closed true} [:name :string]]))
    (is (malli-closed? [:map {:closed true}])))

  (testing "open map schemas"
    (is (not (malli-closed? [:map [:name :string]])))
    (is (not (malli-closed? [:map {} [:name :string]])))
    (is (not (malli-closed? [:map {:closed false} [:name :string]]))))

  (testing "non-map schemas"
    (is (not (malli-closed? :string)))
    (is (not (malli-closed? [:vector :int])))))

(deftest malli-has-fn?-test
  (testing "no functions"
    (is (not (malli-has-fn? :string)))
    (is (not (malli-has-fn? [:map [:name :string]]))))

  (testing "direct functions"
    (is (malli-has-fn? string?))
    (is (malli-has-fn? pos-int?)))

  (testing "functions in vectors"
    (is (malli-has-fn? [:fn string?]))
    (is (malli-has-fn? [:and :string string?])))

  (testing "functions in maps"
    (is (malli-has-fn? {:validator string?}))))
