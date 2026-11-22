(ns schemallic.unit.checks.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.malli :refer [both-maps? comparable-form? fn-bearing-form?
                                    malli-closed? malli-has-fn? malli-schema?
                                    malli-subtype? malli-symbol? malli-valid?
                                    string-base? value-matches-collection-kind?]]))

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

(deftest malli-symbol-detection-test
  (testing "detects symbols starting with 'm/' as Malli schemas"
    (is (malli-symbol? 'm/int))
    (is (malli-symbol? 'm/str)))

  (testing "detects symbols containing 'malli' as Malli schemas"
    (is (malli-symbol? 'my-malli-schema))
    (is (malli-symbol? 'user.malli.type)))

  (testing "returns false for symbols that are not Malli schemas"
    (is (not (malli-symbol? 'not-a-schema)))
    (is (not (malli-symbol? 'foo/bar))))

  (testing "returns false for non-symbol values"
    (is (not (malli-symbol? 42)))
    (is (not (malli-symbol? "m/string")))
    (is (not (malli-symbol? {:a 1})))))

(deftest malli-valid-schemas-test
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

(deftest malli-has-fn-direct-test
  (testing "no functions"
    (is (not (malli-has-fn? :string)))
    (is (not (malli-has-fn? [:map [:name :string]]))))

  (testing "direct functions"
    (is (malli-has-fn? string?))
    (is (malli-has-fn? pos-int?))))

(deftest malli-has-fn-in-vectors-test
  (testing "functions in vectors"
    (is (malli-has-fn? [:fn string?]))
    (is (malli-has-fn? [:and :string string?]))))

(deftest malli-has-fn-in-maps-test
  (testing "functions in maps"
    (is (malli-has-fn? {:validator string?}))))

(deftest fn-bearing-form-detection-test
  (testing "no :fn/:schema nodes"
    (is (not (fn-bearing-form? :string)))
    (is (not (fn-bearing-form? [:int])))
    (is (not (fn-bearing-form? [:map [:name :string]]))))

  (testing "bare :fn/:schema keywords"
    (is (fn-bearing-form? :fn))
    (is (fn-bearing-form? :schema)))

  (testing ":fn/:schema nodes in vectors"
    (is (fn-bearing-form? [:fn pos?]))
    (is (fn-bearing-form? [:and :string [:fn pos?]]))
    (is (fn-bearing-form? [:schema {:registry {:x :string}} :x])))

  (testing ":fn/:schema nodes in maps and nested structures"
    (is (fn-bearing-form? {:validator [:fn pos?]}))
    (is (fn-bearing-form? [:map [:pred [:fn pos?]]]))))

(deftest value-matches-collection-kind?-test
  (testing ":map values"
    (is (value-matches-collection-kind? :map {:a 1}))
    (is (not (value-matches-collection-kind? :map [1 2]))))

  (testing ":vector values"
    (is (value-matches-collection-kind? :vector [1 2]))
    (is (not (value-matches-collection-kind? :vector {:a 1}))))

  (testing ":set values"
    (is (value-matches-collection-kind? :set #{1 2}))
    (is (not (value-matches-collection-kind? :set [1 2]))))

  (testing "unknown kinds default to map-like"
    (is (value-matches-collection-kind? :custom {:a 1}))
    (is (not (value-matches-collection-kind? :custom [1 2])))))

(deftest value-matches-collection-kind?-edge-test
  (testing "scalars do not match collection shapes"
    (doseq [v [nil 42 "string" :keyword]]
      (is (not (value-matches-collection-kind? :map v)))
      (is (not (value-matches-collection-kind? :vector v)))
      (is (not (value-matches-collection-kind? :set v)))
      (is (not (value-matches-collection-kind? :custom v)))))

  (testing "empty collections match their declared shapes"
    (is (value-matches-collection-kind? :map {}))
    (is (value-matches-collection-kind? :vector []))
    (is (value-matches-collection-kind? :set #{}))))

(deftest comparable-form?-test
  (testing "plain schemas without functions are comparable"
    (is (comparable-form? :string))
    (is (comparable-form? [:int]))
    (is (comparable-form? [:map [:name :string]]))
    (is (comparable-form? [:or :int :string])))

  (testing ":fn/:schema node keywords make forms uncomparable"
    (is (not (comparable-form? [:fn pos?])))
    (is (not (comparable-form? [:and :string [:fn pos?]])))
    (is (not (comparable-form? [:schema {:registry {:x :string}} :x]))))

  (testing "raw function objects make forms uncomparable"
    (is (not (comparable-form? string?)))
    (is (not (comparable-form? {:validator pos?})))))

(deftest malli-subtype-relations-test
  (testing "exact matches are subtypes of themselves"
    (doseq [m [[:int] [:number] [:string] [:maybe :number] :int :any]]
      (is (malli-subtype? m m))))

  (testing "primitive widening: s/Int is-a s/Num"
    (is (malli-subtype? [:int] [:number]))
    (is (malli-subtype? :int :number))
    (is (malli-subtype? [:int] :number))
    (is (malli-subtype? :int [:number])))

  (testing "widening is one-directional"
    (is (not (malli-subtype? [:number] [:int])))
    (is (not (malli-subtype? :number :int))))

  (testing "everything is-a s/Any"
    (doseq [sub [[:int] [:number] [:string] [:boolean] [:maybe :number]]]
      (is (malli-subtype? sub [:any]))
      (is (malli-subtype? sub :any))))

  (testing "s/Any is not a subtype of anything else"
    (is (not (malli-subtype? [:any] [:int])))
    (is (not (malli-subtype? [:any] [:number]))))

  (testing "unrelated primitives are not subtypes"
    (is (not (malli-subtype? [:int] [:string])))
    (is (not (malli-subtype? [:string] [:boolean])))
    (is (not (malli-subtype? :int :keyword))))

  (testing "non-primitive forms fall back to exact equality"
    (is (malli-subtype? [:maybe :number] [:maybe :number]))
    (is (not (malli-subtype? [:maybe :int] [:maybe :number])))
    (is (not (malli-subtype? [:map [:id :int]] [:map [:id :string]])))))

(deftest string-base-detection-test
  (testing "bare :string keyword"
    (is (string-base? :string)))

  (testing "vector form [:string ...]"
    (is (string-base? [:string]))
    (is (string-base? [:string {:min 1}]))
    (is (string-base? [:string {:max 50}])))

  (testing "non-string keywords"
    (is (not (string-base? :int)))
    (is (not (string-base? :boolean)))
    (is (not (string-base? :keyword)))
    (is (not (string-base? :number))))

  (testing "vectors with non-string first element"
    (is (not (string-base? [:int])))
    (is (not (string-base? [:vector :string])))
    (is (not (string-base? [:map [:name :string]]))))

  (testing "non-vector non-keyword values"
    (is (not (string-base? "string")))
    (is (not (string-base? 42)))
    (is (not (string-base? nil)))
    (is (not (string-base? #"[a-z]+")))))

(deftest both-maps?-test
  (testing "returns true for two [:map ...] schemas"
    (is (both-maps? [:map [:a :int]] [:map [:b :string]]))
    (is (both-maps? [:map] [:map]))
    (is (both-maps? [:map {:closed true} [:a :int]]
                    [:map {:open true} [:b :string]])))

  (testing "returns false when either is not a map schema"
    (is (not (both-maps? :int [:map [:a :int]])))
    (is (not (both-maps? [:map [:a :int]] :string)))
    (is (not (both-maps? :int :string)))
    (is (not (both-maps? [:= 1] [:map [:a :int]])))
    (is (not (both-maps? [:map [:a :int]] [:= 1]))))

  (testing "returns false for non-sequential values"
    (is (not (both-maps? nil nil)))
    (is (not (both-maps? {} {})))
    (is (not (both-maps? 42 42))))

  (testing "returns false for other sequential types"
    (is (not (both-maps? [:vector :int] [:map [:a :int]])))
    (is (not (both-maps? [:map-of :int :string] [:map [:a :int]])))
    (is (not (both-maps? [:or :int :string] [:and :int :string])))))

(deftest malli-symbol-prefix-and-namespace-test
  (testing "prefix rules for malli symbols"
    (is (malli-symbol? 'm/int))
    (is (malli-symbol? 'schema.malli.user/User))
    (is (not (malli-symbol? 'schema.user/User)))))

(deftest malli-valid-nested-schemas-test
  (testing "nested valid and invalid forms"
    (is (malli-valid? [:map [:xs [:vector :int]]]))
    (is (malli-valid? [:maybe :string]))
    (is (not (malli-valid? [:invalid-type])))))

(deftest malli-has-fn-nested-maps-test
  (testing "functions hidden in nested maps"
    (is (malli-has-fn? {:a {:b string?}}))
    (is (malli-has-fn? [:map [:checks {:validator pos?}]]))
    (is (not (malli-has-fn? [:map [:name :string]])))))

(deftest fn-bearing-form-nested-nodes-test
  (testing "fn/schema keywords hidden in nested collections"
    (is (fn-bearing-form? [:vector [:fn pos?]]))
    (is (fn-bearing-form? {:x [:schema {:registry {}} :x]}))
    (is (not (fn-bearing-form? [:map [:a :int]])))))

(deftest malli-subtype-exact-and-any-test
  (testing "exact complex forms and any supertype"
    (is (malli-subtype? [:map [:id :int]] [:map [:id :int]]))
    (is (malli-subtype? :string [:any]))
    (is (not (malli-subtype? [:int] [:string])))))

(deftest string-base-props-forms-test
  (testing "string vector forms with props"
    (is (string-base? [:string {:min-length 1}]))
    (is (string-base? [:string {:pattern "^a"}]))
    (is (not (string-base? [:int {:min 1}])))))
