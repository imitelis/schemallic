(ns schemallic.unit.transforms.props-test
  (:require
   [clojure.set :as set]
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [malli.generator :as mg]
   [schemallic.core :as s]
   [schemallic.props.core :refer [json-schema-direct-props
                                  json-schema-hint-props
                                  json-schema-vendor-prop-names
                                  json-schema-vendor-props
                                  native-type-props pydantic-alias-props
                                  type-level-props]]
   [schemallic.transforms.numeric :refer [decimals->count digits->count]]
   [schemallic.transforms.props :refer [extract-all-props json-schema-const-value-hints
                                        json-schema-empty-hint json-schema-format-hint
                                        json-schema-hints json-schema-not-contains-hint
                                        json-schema-pattern-hint json-schema-value-hints
                                        json-schema-vendor-hint merge-type-props
                                        normalize-alias-props resolve-props-source
                                        split-props validate-props with-props
                                        wrap-props]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest validate-props-basic-combos-test
  (testing "valid combos pass"
    (is (nil? (validate-props :int {:positive true})))
    (is (nil? (validate-props :string {:min-length 3})))
    (is (nil? (validate-props :vector {:sorted true})))
    (is (nil? (validate-props :string {:non-empty true})))
    (is (nil? (validate-props :vector {:non-empty true})))
    (is (nil? (validate-props :int {:pred odd?}))))

  (testing "throws on string-only props on numeric"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (validate-props :int {:min-length 3})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (validate-props :double {:starts-with "AB"}))))

  (testing "throws on numeric props on string"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (validate-props :string {:positive true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (validate-props :string {:gt 0}))))

  (testing "throws on collection-only props on numeric"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (validate-props :int {:sorted true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (validate-props :double {:min-count 2})))))

(deftest validate-props-cross-type-conflicts-test
  (testing "throws on numeric props on collection"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (validate-props :vector {:positive true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (validate-props :set {:gt 0}))))

  (testing "throws on string-only props on collection"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (validate-props :vector {:min-length 3})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (validate-props :set {:upper-case true}))))

  (testing "throws on collection-only props on string"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (validate-props :string {:sorted true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (validate-props :string {:distinct true}))))

  (testing "throws on restricted props on other type"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for other"
         (validate-props :boolean {:positive true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for other"
         (validate-props :keyword {:sorted true}))))

  (testing "collection props valid on map/map-of/tuple"
    (is (nil? (validate-props :map {:sorted true})))
    (is (nil? (validate-props :map-of {:distinct true})))
    (is (nil? (validate-props :tuple {:min-count 2})))))

(deftest validate-props-ex-data-and-pydantic-test
  (testing "exception ex-data includes :props, :base, :kind"
    (try
      (validate-props :int {:min-length 3})
      (is false "should have thrown")
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= #{:min-length} (:props data)))
          (is (= :int (:base data)))
          (is (= :numeric (:kind data)))))))

  (testing "pydantic props valid on their types"
    (is (nil? (validate-props :int {:max-digits 3})))
    (is (nil? (validate-props :double {:decimal-places 2})))
    (is (nil? (validate-props :string {:pattern "^[a-z]+$"}))))

  (testing "throws on numeric-only pydantic props on string"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (validate-props :string {:max-digits 3})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (validate-props :string {:decimal-places 2}))))

  (testing "throws on string-only pydantic props on numeric"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (validate-props :int {:pattern "^[a-z]+$"}))))

  (testing "throws on pydantic props on collection"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (validate-props :vector {:max-digits 3})))))

(deftest wrap-props-basic-wrapping-test
  (testing "returns base unchanged when props is empty"
    (is (= :int (wrap-props :int {})))
    (is (= [:string] (wrap-props [:string] {}))))

  (testing "wraps with :and and :fn for non-native props"
    (let [result (wrap-props :int {:positive true})]
      (is (= :and (first result)))
      (is (= :int (second result)))
      (is (= 3 (count result)))
      (let [fn-vec (nth result 2)]
        (is (= :fn (first fn-vec)))
        (is (map? (second fn-vec)))
        (is (= :positive (:schemallic/prop (second fn-vec))))
        (is (fn? (nth fn-vec 2)))))))

(deftest wrap-props-structure-and-metadata-test
  (testing "multiple props produce multiple :fn constraints"
    (let [result (wrap-props :int {:positive true :even true})]
      (is (= 4 (count result)))
      (is (= :and (first result)))
      (is (= :int (second result)))
      (is (every? #(and (= :fn (first %)) (map? (second %)) (fn? (nth % 2)))
                  (drop 2 result)))))

  (testing "produces valid malli schema"
    (is (m/validate (wrap-props :int {:min 1}) 5))
    (is (not (m/validate (wrap-props :int {:positive true}) -1))))

  (testing "includes :schemallic/message in :fn opts"
    (let [result (wrap-props :int {:positive true})
          fn-opts (second (nth result 2))]
      (is (= "must be positive" (:schemallic/message fn-opts)))))

  (testing "includes :schemallic/val in :fn opts"
    (let [result (wrap-props :int {:gt 100})
          fn-opts (second (nth result 2))]
      (is (= 100 (:schemallic/val fn-opts)))))

  (testing "validates prop/type compatibility — numeric on numeric"
    (let [result (wrap-props :int {:positive true})]
      (is (= :and (first result)))
      (is (= :int (second result))))
    (let [result (wrap-props :double {:gt 0})]
      (is (= :and (first result)))
      (is (= :double (second result)))))

  (testing "validates prop/type compatibility — string on string"
    (is (string? (:schemallic/message (second (nth (wrap-props :string {:min-length 3}) 2)))))))

(deftest wrap-props-string-and-collection-props-test
  (testing "string constraints on string bases use [:re] without redundant [:fn]"
    (doseq [props [{:contains "admin"}
                   {:starts-with "AB-"}
                   {:ends-with ".clj"}]]
      (let [result (wrap-props :string props)]
        (is (= :re (first result)) (pr-str props))
        (is (fn? (:error/fn (second result))) (pr-str props)))))

  (testing "string :contains validates once and carries the friendly message"
    (let [result (wrap-props :string {:contains "admin"})
          explanation (m/explain result "root-user")]
      (is (m/validate result "admin-user"))
      (is (not (m/validate result "root-user")))
      (is (= 1 (count (:errors explanation))))))

  (testing "collection :contains still uses [:fn]"
    (let [result (wrap-props [:vector :int] {:contains 42})]
      (is (= :and (first result)))
      (is (= :contains (:schemallic/prop (second (nth result 2)))))))

  (testing "string constraint combined with another prop keeps the [:fn] for the other prop"
    (let [result (wrap-props :string {:contains "admin" :lower-case true})]
      (is (= :and (first result)))
      (is (= :re (first (second result))))
      (is (= :lower-case (:schemallic/prop (second (nth result 2)))))))

  (testing "validates prop/type compatibility — collection on collection"
    (is (= :and (first (wrap-props :vector {:sorted true})))))

  (testing "validates prop/type compatibility — polymorphic on string"
    (is (= :and (first (wrap-props :string {:non-empty true})))))

  (testing "validates prop/type compatibility — polymorphic on collection"
    (is (= :and (first (wrap-props :vector {:non-empty true})))))

  (testing "validates prop/type compatibility — pred on any type"
    (is (= :and (first (wrap-props :int {:pred odd?}))))
    (is (= :and (first (wrap-props :string {:pred #(not (str/blank? %))}))))))

(deftest wrap-props-type-enforcement-test
  (testing "throws on string-only props on numeric type"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (wrap-props :int {:min-length 3})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (wrap-props :int {:starts-with "AB"})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (wrap-props :double {:re #"^[a-z]"}))))

  (testing "throws on numeric props on string type"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (wrap-props :string {:positive true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (wrap-props :string {:gt 0})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (wrap-props :string {:even true}))))

  (testing "throws on collection-only props on numeric type"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (wrap-props :int {:sorted true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for numeric"
         (wrap-props :int {:min-count 2}))))

  (testing "throws on numeric props on collection type"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (wrap-props :vector {:positive true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (wrap-props :set {:gt 0}))))

  (testing "throws on string-only props on collection type"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (wrap-props :vector {:min-length 3})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for collection"
         (wrap-props :set {:upper-case true}))))

  (testing "throws on collection-only props on string type"
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (wrap-props :string {:sorted true})))
    (is (thrown-with-msg?
         ExceptionInfo #"Invalid props for string"
         (wrap-props :string {:distinct true}))))

  (testing "exception includes :props, :base, :kind in ex-data"
    (try
      (wrap-props :int {:min-length 3})
      (is false "should have thrown")
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= #{:min-length} (:props data)))
          (is (= :int (:base data)))
          (is (= :numeric (:kind data)))))))

  (testing "native props (:min :max) bypass validation"
    (is (some? (wrap-props :int {:min 1})))
    (is (some? (wrap-props :string {:max 50})))))

(deftest wrap-props-pydantic-and-formats-test
  (testing ":pattern on string bases uses [:re] with friendly message"
    (let [result (wrap-props :string {:pattern "^[a-z]+$"})]
      (is (= :re (first result)))
      (is (= "must match the pattern ^[a-z]+$" (:schemallic/message (second result))))
      (is (m/validate result "abc"))
      (is (not (m/validate result "AbC")))
      (is (m/validate result (mg/generate result {:seed 42})))))

  (testing ":max-digits wraps numeric bases with [:fn] and validates"
    (let [result (wrap-props :int {:max-digits 3})]
      (is (= :and (first result)))
      (is (= :max-digits (:schemallic/prop (second (nth result 2)))))
      (is (= "must have at most 3 digits" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result 123))
      (is (m/validate result -12))
      (is (m/validate result 100))
      (is (not (m/validate result 1234)))))

  (testing ":decimal-places wraps numeric bases with [:fn] and validates"
    (let [result (wrap-props :double {:decimal-places 2})]
      (is (= :and (first result)))
      (is (= :decimal-places (:schemallic/prop (second (nth result 2)))))
      (is (= "must have at most 2 decimal places" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result 1.5))
      (is (m/validate result 1.50))
      (is (not (m/validate result 1.234)))))

  (testing ":divisor-of validates the bound is divisible by the value"
    (let [result (wrap-props :int {:divisor-of 60})]
      (is (= :divisor-of (:schemallic/prop (second (nth result 2)))))
      (is (= "must be a divisor of 60" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result 6))
      (is (m/validate result 1))
      (is (not (m/validate result 7)))))

  (testing ":fn is an alias of :pred -- raw fn called with the value"
    (let [result (wrap-props :int {:fn pos?})]
      (is (= :fn (:schemallic/prop (second (nth result 2)))))
      (is (str/starts-with? (:schemallic/message (second (nth result 2))) "must satisfy"))
      (is (m/validate result 5))
      (is (not (m/validate result -5)))))

  (testing ":min-digits counts every written digit (PIN-style)"
    (let [result (wrap-props :int {:min-digits 3})]
      (is (= "must have at least 3 digits" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result 100))
      (is (m/validate result 1234))
      (is (m/validate result -123))
      (is (not (m/validate result 99)))
      (is (not (m/validate result 7)))))

  (testing ":not-contains works on strings and collections"
    (let [s (wrap-props :string {:not-contains "spam"})]
      (is (m/validate s "clean ham"))
      (is (not (m/validate s "spam and eggs")))
      (is (= "must not contain \"spam\"" (:schemallic/message (second (nth s 2))))))
    (let [c (wrap-props [:vector :string] {:not-contains "x"})]
      (is (m/validate c ["a" "b"]))
      (is (not (m/validate c ["a" "x"])))))

  (testing ":unique rejects duplicate elements"
    (let [result (wrap-props [:vector :int] {:unique true})]
      (is (= :unique (:schemallic/prop (second (nth result 2)))))
      (is (= "must have unique elements" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result [1 2 3]))
      (is (m/validate result []))
      (is (not (m/validate result [1 2 2])))))

  (testing ":finite accepts normal numbers, rejects NaN and infinities"
    (let [result (wrap-props :double {:finite true})]
      (is (= "must be a finite number" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result 3.14))
      (is (m/validate result -0.5))
      (is (not (m/validate result Double/NaN)))
      (is (not (m/validate result Double/POSITIVE_INFINITY)))
      (is (not (m/validate result Double/NEGATIVE_INFINITY)))))

  (testing ":blank requires blank strings"
    (let [result (wrap-props :string {:blank true})]
      (is (= "must be blank" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result ""))
      (is (m/validate result "   "))
      (is (not (m/validate result " x ")))
      (is (not (m/validate result "x")))))

  (testing ":format compiles known formats to [:re] on string bases"
    (doseq [[fmt sample] {:email     "ana@example.com"
                          :uuid      "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"
                          :uri       "mailto:ana@example.com"
                          :url       "https://example.com/x"
                          :date      "2024-05-01"
                          :date-time "2024-05-01T10:00:00Z"
                          :time      "23:59:59"
                          :ipv4      "192.168.1.1"
                          :ipv6      "2001:0db8:85a3:0000:0000:8a2e:0370:7334"
                          :phone     "+351912345678"
                          :slug      "my-post-title-2"
                          :semver    "1.2.3"
                          :color     "#FF5733"
                          :base64    "SGVsbG8="}]
      (let [schema (wrap-props :string {:format fmt})]
        (is (m/validate schema sample) (name fmt))))
    (let [schema (wrap-props :string {:format :email})]
      (is (not (m/validate schema "nope@@x")))
      (is (= "must be a valid email" (:schemallic/message (second schema))))))

  (testing "kind enforcement for new props"
    (is (thrown? ExceptionInfo (wrap-props :string {:finite true})))
    (is (thrown? ExceptionInfo (wrap-props :int {:blank true})))))

(deftest wrap-props-gen-hints-test
  (testing "wrap-props wires gen-hints into the generated schema"
    (let [result (wrap-props [:vector :int] {:sorted true})]
      (is (= :and (first result)))
      (is (= :vector (first (second result))))
      (is (fn? (get-in result [1 1 :gen/fmap]))))

    (let [result (wrap-props [:vector :double] {:sorted-desc true})]
      (is (= :and (first result)))
      (is (fn? (get-in result [1 1 :gen/fmap]))))

    (let [result (wrap-props [:vector :int] {:min-count 5})]
      (is (= [:vector {:min 5} :int] (get-in result [1 1 :gen/schema])))))

  (testing "malli generator produces sorted data"
    (is (m/validate (wrap-props [:vector :int] {:sorted true})
                    (mg/generate (wrap-props [:vector :int] {:sorted true}) {:size 100})))
    (is (m/validate (wrap-props [:vector :double] {:sorted-desc true})
                    (mg/generate (wrap-props [:vector :double] {:sorted-desc true}) {:size 100}))))

  (testing "sorted :gen/fmap output remains valid against the wrapped :fn"
    (let [result (wrap-props [:vector :double] {:sorted-desc true})]
      (dotimes [i 5]
        (let [value (mg/generate result {:size 100 :seed i})]
          (is (m/validate result value))
          (is (apply >= value))))))

  (testing "sorted-desc output is actually non-degenerate (multiple elements)"
    (let [result (wrap-props [:vector :double] {:sorted-desc true})
          value (mg/generate result {:size 200 :seed 42})]
      (is (> (count value) 1) (str "expected non-trivial sorted vector, got " value))))

  (testing "malli generator honors min-count via :gen/schema"
    (let [result (wrap-props [:vector :int] {:min-count 20})]
      (dotimes [i 5]
        (let [value (mg/generate result {:size 10 :seed i})]
          (is (m/validate result value))
          (is (>= (count value) 20))))))

  (testing "malli generator produces sorted sets"
    (let [result (wrap-props [:set :int] {:sorted true})]
      (dotimes [i 5]
        (let [value (mg/generate result {:size 30 :seed i})]
          (is (m/validate result value))
          (is (apply <= value))))))

  (testing "malli generator produces sorted maps"
    (let [result (wrap-props [:map-of :keyword :int] {:sorted true})]
      (dotimes [i 5]
        (let [value (mg/generate result {:size 20 :seed i})]
          (is (m/validate result value))
          (is (every? (fn [[a b]] (<= (compare a b) 0))
                      (partition 2 1 (map key (seq value)))))))))

  (testing "malli generator produces values within :max-digits"
    (doseq [result [(wrap-props :int {:max-digits 3})
                    (wrap-props [:int] {:max-digits 3})
                    (wrap-props :double {:max-digits 3})]]
      (dotimes [i 5]
        (let [value (mg/generate result {:size 10 :seed i})]
          (is (m/validate result value) (str "generated " (pr-str value)))
          (is (<= (digits->count value) 3))))))

  (testing "malli generator produces values within :decimal-places"
    (doseq [result [(wrap-props :double {:decimal-places 2})
                    (wrap-props [:double {:min 1}] {:decimal-places 2})]]
      (dotimes [i 5]
        (let [value (mg/generate result {:size 10 :seed i})]
          (is (m/validate result value) (str "generated " (pr-str value)))
          (is (<= (decimals->count value) 2)))))))

(deftest wrap-props-error-test
  (testing ":error/fn is included in [:fn] opts"
    (let [result (wrap-props :int {:positive true})
          fn-opts (second (nth result 2))]
      (is (fn? (:error/fn fn-opts)))
      (is (= "must be positive" ((:error/fn fn-opts) {:value -1} nil)))))

  (testing ":error/fn for :gt prop"
    (let [result (wrap-props :int {:gt 100})
          fn-opts (second (nth result 2))]
      (is (= "must be greater than 100" ((:error/fn fn-opts) {:value 50} nil)))))

  (testing ":error/fn for :pred prop (fallback)"
    (let [result (wrap-props :int {:pred even?})
          fn-opts (second (nth result 2))]
      (is (re-find #"must satisfy" ((:error/fn fn-opts) {:value 3} nil))))))

(deftest split-props-test
  (testing "returns [nil nil] for nil input"
    (is (= [nil nil] (split-props nil))))

  (testing "separates type-level from entry-level props"
    (let [[t-props e-props] (split-props {:min 1 :doc "age" :gt 0 :description "Person's age"})]
      (is (= {:min 1 :gt 0} t-props))
      (is (= {:doc "age" :description "Person's age"} e-props))))

  (testing "returns empty maps for no type-level props"
    (let [[t-props e-props] (split-props {:doc "note"})]
      (is (= {} t-props))
      (is (= {:doc "note"} e-props))))

  (testing "returns empty maps for empty input"
    (let [[t-props e-props] (split-props {})]
      (is (= {} t-props))
      (is (= {} e-props)))))

(deftest normalize-alias-props-test
  (testing "maps pydantic aliases to canonical props"
    (is (= {:distinct true} (normalize-alias-props {:unique-items true}))))

  (testing "leaves canonical and unrelated props unchanged"
    (is (= {:min 5 :gt 3} (normalize-alias-props {:min 5 :gt 3})))
    (is (= {:doc "age"} (normalize-alias-props {:doc "age"}))))

  (testing "handles mixed aliases and empty input"
    (is (= {:distinct true}
           (normalize-alias-props {:unique-items true})))
    (is (= {} (normalize-alias-props {})))))

(deftest merge-type-props-merging-test
  (testing "returns converted unchanged when type-props is empty"
    (is (= :int (merge-type-props :int {})))
    (is (= [:string] (merge-type-props [:string] {}))))

  (testing "merges native props into vector type"
    (let [result (merge-type-props [:int] {:min 1 :max 100})]
      (is (= [:int {:min 1 :max 100}] result))))

  (testing "merges native props into existing prop map"
    (let [result (merge-type-props [:map {:closed true} [:x :int]] {:min 1})]
      (is (= [:map {:closed true :min 1} [:x :int]] result))))

  (testing "wraps non-native props via wrap-props"
    (let [result (merge-type-props :int {:positive true})]
      (is (= :and (first result)))
      (is (= :int (second result)))
      (let [fn-vec (nth result 2)]
        (is (= :fn (first fn-vec)))
        (is (map? (second fn-vec)))
        (is (= :positive (:schemallic/prop (second fn-vec))))
        (is (fn? (nth fn-vec 2))))))

  (testing "combines native merge with non-native wrap"
    (let [result (merge-type-props [:int] {:min 1 :positive true})]
      (is (= :and (first result)))
      (is (= :int (first (second result))))
      (is (= 1 (:min (second (second result)))))
      (is (= 0 (:json-schema/exclusiveMinimum (second (second result)))))))

  (testing "non-vector base becomes [base native]"
    (let [result (merge-type-props :int {:min 1})]
      (is (= [:int {:min 1}] result))))

  (testing ":ge/:le are first-class wrapper props (independent of :min/:max)"
    (let [ge (merge-type-props :int {:ge 5})
          le (merge-type-props :int {:le 100})]
      (is (= :and (first ge)))
      (is (= :int (second ge)))
      (is (= :ge (:schemallic/prop (second (nth ge 2)))))
      (is (= "must be greater than or equal to 5"
             (:schemallic/message (second (nth ge 2)))))
      (is (= :le (:schemallic/prop (second (nth le 2)))))
      (is (= "must be less than or equal to 100"
             (:schemallic/message (second (nth le 2)))))
      (is (m/validate ge 5))
      (is (not (m/validate ge 4)))
      (is (m/validate le 100))
      (is (not (m/validate le 101)))))

  (testing ":min/:max stay native while :ge/:le wrap -- both usable together"
    (let [result (merge-type-props [:int] {:min 1 :ge 5})]
      (is (= 1 (:min (second (second result)))))
      (is (= 5 (:json-schema/minimum (second (second result)))))
      (is (= :ge (:schemallic/prop (second (nth result 2)))))))

  (testing ":ge/:le rejected on non-numeric bases"
    (is (thrown? ExceptionInfo (merge-type-props [:vector :int] {:ge 3})))
    (is (thrown? ExceptionInfo (merge-type-props :string {:le 10}))))

  (testing "pydantic :unique-items normalizes to :distinct and wraps via [:fn]"
    (let [result (merge-type-props [:vector :int] {:unique-items true})]
      (is (= :and (first result)))
      (is (= :distinct (:schemallic/prop (second (nth result 2)))))
      (is (= "must have distinct elements" (:schemallic/message (second (nth result 2)))))
      (is (m/validate result [1 2 3]))
      (is (not (m/validate result [1 2 1]))))))

(deftest with-props-merging-test
  (testing "creates the props map when absent"
    (is (= [:int {:min 1}] (with-props [:int] {:min 1}))))

  (testing "merges props into an existing props map"
    (is (= [:int {:min 1 :max 100}] (with-props [:int {:min 1}] {:max 100})))
    (is (= [:map {:closed true :min 1} [:a :int]]
           (with-props [:map {:closed true} [:a :int]] {:min 1}))))

  (testing "preserves children"
    (is (= [:vector {:max 3} :int :string] (with-props [:vector :int :string] {:max 3})))
    (is (= [:set {:min 2} :keyword] (with-props [:set :keyword] {:min 2}))))

  (testing "returns non-vector bases unchanged"
    (is (= :int (with-props :int {:min 1})))
    (is (= :string (with-props :string {:max 5}))))

  (testing "does not mutate the original base"
    (let [base [:int {:min 1}]]
      (with-props base {:max 5})
      (is (= [:int {:min 1}] base)))))

(deftest resolve-props-source-fallbacks-test
  (testing "returns (meta v) when non-nil"
    (let [v (with-meta 'int {:min 1})]
      (is (= {:min 1} (resolve-props-source v :x {})))))

  (testing "returns nil when value has no metadata and entry-meta is empty"
    (is (nil? (resolve-props-source 'int :x {}))))

  (testing "falls back to entry-meta for plain keyword key"
    (is (= {:min 1 :doc "age"} (resolve-props-source 'int :x {:x {:min 1 :doc "age"}}))))

  (testing "metadata on value takes precedence over entry-meta"
    (let [v (with-meta 'int {:from-value true})]
      (is (= {:from-value true} (resolve-props-source v :x {:x {:from-entry true}})))))

  (testing "falls back to entry-meta[k] when (meta v) returns empty map"
    (let [v (with-meta 'int {})]
      (is (= {:min 1} (resolve-props-source v :x {:x {:min 1}})))))

  (testing "uses :k field for optional-key lookup"
    (let [opt-k (s/optional-key :email)]
      (is (= {:min 1} (resolve-props-source 'string opt-k {:email {:min 1}})))))

  (testing "returns nil when key not found in entry-meta and no metadata"
    (is (nil? (resolve-props-source 'string :missing {:other {:min 1}})))))

(deftest extract-all-props-sources-test
  (testing "returns empty props when no metadata"
    (let [{:keys [type-props entry-props v-to-convert is-nested]}
          (extract-all-props :x 'int {})]
      (is (= nil type-props))
      (is (= nil entry-props))
      (is (= 'int v-to-convert))
      (is (not is-nested))))

  (testing "extracts props from IObj metadata"
    (let [v (with-meta 'int {:min 1 :doc "age"})
          {:keys [type-props entry-props v-to-convert is-nested]}
          (extract-all-props :x v {})]
      (is (= {:min 1} type-props))
      (is (= {:doc "age"} entry-props))
      (is (= 'int v-to-convert))
      (is (not is-nested))))

  (testing "falls back to entry-meta for non-IObj values"
    (let [{:keys [type-props entry-props v-to-convert]}
          (extract-all-props :x 'int {:x {:min 1 :doc "age"}})]
      (is (= {:min 1} type-props))
      (is (= {:doc "age"} entry-props))
      (is (= 'int v-to-convert)))))

(deftest extract-all-props-precedence-and-nested-test
  (testing "metadata on value takes precedence over entry-meta"
    (let [v (with-meta 'int {:from-value true})
          {:keys [entry-props]}
          (extract-all-props :x v {:x {:from-entry true}})]
      (is (= {:from-value true} entry-props))))

  (testing "nested map keeps its metadata and is-nested is true"
    (let [v (with-meta {:bio 'string} {:closed true})
          {:keys [v-to-convert is-nested]}
          (extract-all-props :profile v {})]
      (is (= v v-to-convert))
      (is is-nested)))

  (testing "nested set keeps its metadata and is-nested is true"
    (let [v (with-meta #{'keyword} {:description "tags"})
          {:keys [v-to-convert is-nested]}
          (extract-all-props :tags v {})]
      (is (= v v-to-convert))
      (is is-nested))))

(deftest extract-all-props-optional-key-and-stripping-test
  (testing "optional key lookup uses :k from s/optional-key"
    (let [{:keys [type-props]}
          (extract-all-props (s/optional-key :email) 'string
                             {(s/optional-key :email) {:min 1}})]
      (is (= {:min 1} type-props))))

  (testing "strips metadata from non-nested IObj values"
    (let [v (with-meta 'int {:some-prop true})
          {:keys [v-to-convert is-nested]}
          (extract-all-props :x v {})]
      (is (nil? (meta v-to-convert)))
      (is (not is-nested)))))

(deftest with-props-non-vector-unchanged-test
  (testing "non-vector bases pass through"
    (is (= :int (with-props :int {:min 1})))
    (is (= :string (with-props :string {:max 5})))
    (is (= :boolean (with-props :boolean {})))))

(deftest validate-props-pydantic-valid-types-test
  (testing "pydantic props valid on their types"
    (is (nil? (validate-props :int {:max-digits 3})))
    (is (nil? (validate-props :double {:decimal-places 2})))
    (is (nil? (validate-props :string {:pattern "^[a-z]+$"})))))

(deftest wrap-props-pred-across-bases-test
  (testing ":pred works on scalar and collection bases"
    (is (= :and (first (wrap-props :int {:pred odd?}))))
    (is (= :and (first (wrap-props :string {:pred #(not (str/blank? %))}))))
    (is (= :and (first (wrap-props :vector {:pred coll?}))))))

(deftest merge-type-props-native-defaults-test
  (testing "empty props and native-only props"
    (is (= :int (merge-type-props :int {})))
    (is (= [:int {:min 1 :max 10}] (merge-type-props [:int] {:min 1 :max 10})))
    (is (= [:int {:min 1}] (merge-type-props :int {:min 1})))))

(deftest resolve-props-source-optional-key-test
  (testing "optional keys resolve through :k"
    (let [opt-k (s/optional-key :email)]
      (is (= {:min 1} (resolve-props-source 'string opt-k {:email {:min 1}}))))))

(deftest extract-all-props-metadata-stripping-test
  (testing "non-nested metadata is stripped from converted value"
    (let [v (with-meta 'int {:some-prop true})
          {:keys [v-to-convert is-nested]}
          (extract-all-props :x v {})]
      (is (= 'int v-to-convert))
      (is (nil? (meta v-to-convert)))
      (is (not is-nested)))))

(deftest json-schema-value-hints-test
  (testing "maps direct value props to JSON Schema keywords"
    (is (= {} (json-schema-value-hints {})))
    (is (= {:json-schema/minLength 1 :json-schema/maxLength 50}
           (json-schema-value-hints {:min-length 1 :max-length 50})))
    (is (= {:json-schema/minItems 1 :json-schema/maxItems 10
            :json-schema/uniqueItems true}
           (json-schema-value-hints {:min-count 1 :max-count 10 :distinct true})))
    (is (= {:json-schema/uniqueItems true}
           (json-schema-value-hints {:unique true})))
    (is (= {:json-schema/minimum 18 :json-schema/maximum 150}
           (json-schema-value-hints {:ge 18 :le 150})))
    (is (= {:json-schema/exclusiveMinimum 0 :json-schema/exclusiveMaximum 100
            :json-schema/multipleOf 5}
           (json-schema-value-hints {:gt 0 :lt 100 :multiple-of 5})))))

(deftest json-schema-const-value-hints-test
  (testing "maps fixed-value props to JSON Schema keywords"
    (is (= {} (json-schema-const-value-hints {})))
    (is (= {:json-schema/exclusiveMinimum 0}
           (json-schema-const-value-hints {:positive true})))
    (is (= {:json-schema/exclusiveMaximum 0}
           (json-schema-const-value-hints {:negative true})))
    (is (= {:json-schema/multipleOf 2}
           (json-schema-const-value-hints {:even true})))
    (is (= {:json-schema/not {:multipleOf 2}}
           (json-schema-const-value-hints {:odd true})))
    (is (= {:json-schema/exclusiveMinimum 0 :json-schema/multipleOf 2}
           (json-schema-const-value-hints {:positive true :even true})))))

(deftest json-schema-format-hint-test
  (testing "emits format hints only for known JSON Schema formats"
    (is (= nil (json-schema-format-hint {})))
    (is (= {:json-schema/format "email"}
           (json-schema-format-hint {:format :email})))
    (is (= {:json-schema/format "uri"}
           (json-schema-format-hint {:format :url})))
    (is (= nil (json-schema-format-hint {:format :slug})))))

(deftest json-schema-empty-hint-test
  (testing "emits kind-aware min/max size hints"
    (is (= nil (json-schema-empty-hint :string {})))
    (is (= {:json-schema/minLength 1}
           (json-schema-empty-hint :string {:non-empty true})))
    (is (= {:json-schema/maxLength 0}
           (json-schema-empty-hint :string {:empty true})))
    (is (= {:json-schema/minItems 1}
           (json-schema-empty-hint :collection {:non-empty true})))
    (is (= {:json-schema/maxItems 0}
           (json-schema-empty-hint :collection {:empty true}))))
  (testing "nil kind falls back to item keywords"
    (is (= {:json-schema/minItems 1}
           (json-schema-empty-hint nil {:non-empty true})))))

(deftest json-schema-pattern-hint-test
  (testing "emits pattern or allOf hints for string pattern props"
    (is (= nil (json-schema-pattern-hint :string :string {})))
    (is (= {:json-schema/pattern "^[^A-Z]*$"}
           (json-schema-pattern-hint :string :string {:lower-case true})))
    (is (= {:json-schema/allOf [{:pattern "^[^A-Z]*$"} {:pattern "(?s)^.*\\S.*$"}]}
           (json-schema-pattern-hint :string :string
                                     {:lower-case true :non-blank true})))
    (is (= {:json-schema/allOf [{:pattern "^[^a-z]*$"}]}
           (json-schema-pattern-hint :string :string
                                     {:upper-case true :re #"[A-Z0-9]{8,}$"})))
    (is (= {:json-schema/allOf [{:pattern "^\\s*$"}]}
           (json-schema-pattern-hint [:re #"^$"] :string {:blank true})))))

(deftest json-schema-not-contains-hint-test
  (testing "emits not/pattern hint only for string :not-contains"
    (is (= nil (json-schema-not-contains-hint :string {})))
    (is (= {:json-schema/not {:type "string" :pattern ".*test.*"}}
           (json-schema-not-contains-hint :string {:not-contains "test"})))
    (is (= nil (json-schema-not-contains-hint :collection {:not-contains :banned})))))

(deftest json-schema-vendor-hint-test
  (testing "emits x-schemallic-props for props without standard equivalents"
    (is (= nil (json-schema-vendor-hint :int :numeric {:positive true})))
    (is (= {:json-schema/x-schemallic-props {:finite "must be a finite number"}}
           (json-schema-vendor-hint :number :numeric {:finite true})))
    (is (= {:json-schema/x-schemallic-props {:sorted "must be sorted"}}
           (json-schema-vendor-hint [:vector :int] :collection {:sorted true})))
    (is (= {:json-schema/x-schemallic-props {:contains "must contain \":ok\""}}
           (json-schema-vendor-hint [:vector :keyword] :collection {:contains :ok}))))
  (testing "does not emit vendor hints for handled string/re props"
    (is (= nil (json-schema-vendor-hint :string :string {:contains "@"})))
    (is (= nil (json-schema-vendor-hint :string :string {:not-contains "test"})))
    (is (= nil (json-schema-vendor-hint :string :string {:format :email})))))

(deftest json-schema-hints-direct-props-test
  (testing "no props yields no hints"
    (is (= {} (json-schema-hints :int {})))
    (is (= {} (json-schema-hints :string {}))))

  (testing "value-carrying props map to JSON Schema keywords"
    (is (= {:json-schema/minLength 1 :json-schema/maxLength 50}
           (json-schema-hints :string {:min-length 1 :max-length 50})))
    (is (= {:json-schema/minItems 1 :json-schema/maxItems 10
            :json-schema/uniqueItems true}
           (json-schema-hints [:vector :string]
                              {:min-count 1 :max-count 10 :distinct true})))
    (is (= {:json-schema/uniqueItems true}
           (json-schema-hints [:vector :int] {:unique true})))
    (is (= {:json-schema/minimum 18 :json-schema/maximum 150}
           (json-schema-hints :int {:ge 18 :le 150})))
    (is (= {:json-schema/exclusiveMinimum 0 :json-schema/exclusiveMaximum 100
            :json-schema/multipleOf 5}
           (json-schema-hints :number
                              {:gt 0 :lt 100 :multiple-of 5}))))

  (testing "constant and format hints"
    (is (= {:json-schema/exclusiveMinimum 0 :json-schema/multipleOf 2}
           (json-schema-hints :int {:positive true :even true})))
    (is (= {:json-schema/exclusiveMaximum 0}
           (json-schema-hints :int {:negative true})))
    (is (= {:json-schema/format "email"}
           (json-schema-hints :string {:format :email})))
    (is (= {:json-schema/format "uri"}
           (json-schema-hints :string {:format :url})))
    (is (= {} (json-schema-hints :string {:format :slug})))))

(deftest json-schema-hints-kind-dependent-props-test
  (testing ":non-empty and :empty are kind-aware"
    (is (= {:json-schema/minLength 1}
           (json-schema-hints :string {:non-empty true})))
    (is (= {:json-schema/maxLength 0}
           (json-schema-hints :string {:empty true})))
    (is (= {:json-schema/minItems 1}
           (json-schema-hints [:vector :int] {:non-empty true})))
    (is (= {:json-schema/maxItems 0}
           (json-schema-hints [:vector :int] {:empty true}))))

  (testing "explicit bounds take precedence over :non-empty/:empty"
    (is (= {:json-schema/minLength 5}
           (json-schema-hints :string {:non-empty true :min-length 5})))
    (is (= {:json-schema/minItems 2}
           (json-schema-hints [:vector :int] {:non-empty true :min-count 2})))))

(deftest json-schema-hints-pattern-and-not-test
  (testing ":odd emits a not multipleOf 2 hint"
    (is (= {:json-schema/not {:multipleOf 2}}
           (json-schema-hints :int {:odd true})))
    (is (= {:json-schema/exclusiveMinimum 0 :json-schema/multipleOf 2
            :json-schema/not {:multipleOf 2}}
           (json-schema-hints :int {:positive true :even true :odd true}))))

  (testing "string pattern/not hints"
    (is (= {:json-schema/pattern "^\\s*$"}
           (json-schema-hints :string {:blank true})))
    (is (= {:json-schema/pattern "(?s)^.*\\S.*$"}
           (json-schema-hints :string {:non-blank true})))
    (is (= {:json-schema/pattern "^[^A-Z]*$"}
           (json-schema-hints :string {:lower-case true})))
    (is (= {:json-schema/pattern "^[^a-z]*$"}
           (json-schema-hints :string {:upper-case true})))
    (is (= {:json-schema/not {:type "string" :pattern ".*test.*"}}
           (json-schema-hints :string {:not-contains "test"})))
    (is (= {:json-schema/x-schemallic-props {:notContains "must not contain \":banned\""}}
           (json-schema-hints [:vector :int] {:not-contains :banned}))))

  (testing "pattern hints do not overwrite existing [:re] patterns"
    (is (= {:json-schema/allOf [{:pattern "^[^a-z]*$"}]}
           (json-schema-hints :string {:upper-case true :re #"[A-Z0-9]{8,}$"})))
    (is (= {:json-schema/allOf [{:pattern "^\\s*$"}]}
           (json-schema-hints [:re #"^$"] {:blank true})))
    (is (= {:json-schema/allOf [{:pattern "^[^A-Z]*$"} {:pattern "(?s)^.*\\S.*$"}]}
           (json-schema-hints :string {:lower-case true :non-blank true})))))

(deftest json-schema-hints-vendor-extension-test
  (testing "props with no standard equivalent emit humanized x-schemallic-props messages"
    (is (= {:json-schema/x-schemallic-props {:finite "must be a finite number"}}
           (json-schema-hints :number {:finite true})))
    (is (= {:json-schema/x-schemallic-props {:divisorOf "must be a divisor of 24"
                                             :minDigits "must have at least 4 digits"
                                             :maxDigits "must have at most 3 digits"
                                             :decimalPlaces "must have at most 2 decimal places"}}
           (json-schema-hints :int {:divisor-of 24 :min-digits 4
                                    :max-digits 3 :decimal-places 2})))
    (is (= {:json-schema/x-schemallic-props {:sorted "must be sorted"}}
           (json-schema-hints [:vector :int] {:sorted true})))
    (is (= {:json-schema/x-schemallic-props {:sortedDesc "must be sorted in descending order"}}
           (json-schema-hints [:vector :int] {:sorted-desc true})))
    (is (= {:json-schema/x-schemallic-props {:notContains "must not contain \":banned\""
                                             :contains "must contain \":ok\""}}
           (json-schema-hints [:vector :keyword]
                              {:not-contains :banned :contains :ok})))
    (is (= {:json-schema/x-schemallic-props {:pred "must satisfy (fn [x] (pos? x))"}}
           (json-schema-hints :int {:pred '(fn [x] (pos? x))})))
    (is (= {:json-schema/exclusiveMinimum 0
            :json-schema/x-schemallic-props {:finite "must be a finite number"}}
           (json-schema-hints :number {:positive true :finite true})))
    (is (= {:json-schema/exclusiveMinimum 0 :json-schema/multipleOf 2}
           (json-schema-hints :int {:positive true :even true})))))

(deftest json-schema-hints-prop-catalog-coverage-test
  (let [re-props #{:re :pattern :starts-with :ends-with :contains :format}
        covered (set/union native-type-props re-props
                           json-schema-direct-props (set (keys pydantic-alias-props)))]
    (testing "every type-level prop is either native, re-based, or hinted"
      (is (= type-level-props covered))
      (is (empty? (set/difference type-level-props covered))))
    (testing "emitted hint keys are all declared"
      (is (= json-schema-hint-props
             (into #{}
                   (mapcat keys)
                   [(json-schema-hints :string
                                       {:min-length 1 :max-length 2 :min-count 1 :max-count 2
                                        :distinct true :gt 0 :ge 0 :lt 1 :le 1
                                        :multiple-of 2 :positive true :negative true
                                        :even true :odd true :format :email
                                        :not-contains "test"})
                    (json-schema-hints :string {:lower-case true})
                    (json-schema-hints :string {:lower-case true :re #"^x$"})
                    (json-schema-hints :int {:finite true})]))))
    (testing "vendor extension keys are all declared in camelCase"
      (is (every? #(contains? json-schema-vendor-prop-names %)
                  (concat json-schema-vendor-props [:contains :not-contains])))
      (is (every? #(not (str/includes? (name %) "-"))
                  (vals json-schema-vendor-prop-names))))))
