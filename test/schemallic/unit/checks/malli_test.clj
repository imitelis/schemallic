(ns schemallic.unit.checks.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.malli :refer [both-maps? malli-closed? malli-has-fn?
                                    malli-schema? malli-symbol? malli-valid?
                                    string-base?]]))

(deftest malli-schema?-test
  (testing "valid malli schemas (vector with keyword first)"
    (is (malli-schema? [:string]))
    (is (malli-schema? [:int]))
    (is (malli-schema? [:map [:a :int]]))
    (is (malli-schema? [:vector :string]))
    (is (malli-schema? [:enum :a :b :c]))
    (is (malli-schema? [:maybe :int]))
    (is (malli-schema? [:or :int :string])))

  (testing "non-malli forms"
    (is (not (malli-schema? "string")))
    (is (not (malli-schema? 42)))
    (is (not (malli-schema? nil)))
    (is (not (malli-schema? {:a 1})))
    (is (not (malli-schema? '(fn [x] x))))
    (is (not (malli-schema? :string)))
    (is (not (malli-schema? :int)))))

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

(deftest both-maps?-test
  (testing "returns true for two [:map ...] schemas"
    (is (true? (both-maps? [:map [:a :int]] [:map [:b :string]])))
    (is (true? (both-maps? [:map] [:map])))
    (is (true? (both-maps? [:map {:closed true} [:a :int]]
                           [:map {:open true} [:b :string]]))))

  (testing "returns false when either is not a map schema"
    (is (false? (both-maps? :int [:map [:a :int]])))
    (is (false? (both-maps? [:map [:a :int]] :string)))
    (is (false? (both-maps? :int :string)))
    (is (false? (both-maps? [:= 1] [:map [:a :int]])))
    (is (false? (both-maps? [:map [:a :int]] [:= 1]))))

  (testing "returns false for non-sequential values"
    (is (false? (both-maps? nil nil)))
    (is (false? (both-maps? {} {})))
    (is (false? (both-maps? 42 42))))

  (testing "returns false for other sequential types"
    (is (false? (both-maps? [:vector :int] [:map [:a :int]])))
    (is (false? (both-maps? [:map-of :int :string] [:map [:a :int]])))
    (is (false? (both-maps? [:or :int :string] [:and :int :string])))))

(deftest string-base?-test
  (testing "bare :string keyword"
    (is (true? (string-base? :string))))

  (testing "vector form [:string ...]"
    (is (true? (string-base? [:string])))
    (is (true? (string-base? [:string {:min 1}])))
    (is (true? (string-base? [:string {:max 50}]))))

  (testing "non-string keywords"
    (is (false? (string-base? :int)))
    (is (false? (string-base? :boolean)))
    (is (false? (string-base? :keyword)))
    (is (false? (string-base? :number))))

  (testing "vectors with non-string first element"
    (is (false? (string-base? [:int])))
    (is (false? (string-base? [:vector :string])))
    (is (false? (string-base? [:map [:name :string]]))))

  (testing "non-vector non-keyword values"
    (is (false? (string-base? "string")))
    (is (false? (string-base? 42)))
    (is (false? (string-base? nil)))
    (is (false? (string-base? #"[a-z]+")))))
