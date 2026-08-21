(ns schemallic.unit.transforms.props-test
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [malli.generator :as mg]
   [schemallic.core :as s]
   [schemallic.transforms.numeric :refer [decimals->count digits->count]]
   [schemallic.transforms.props :refer [extract-all-props merge-type-props
                                        normalize-alias-props
                                        resolve-props-source split-props
                                        validate-props with-props wrap-props]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest validate-props-test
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
         (validate-props :double {:min-count 2}))))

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
    (is (nil? (validate-props :tuple {:min-count 2}))))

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

(deftest wrap-props-test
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
        (is (fn? (nth fn-vec 2))))))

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
    (is (string? (:schemallic/message (second (nth (wrap-props :string {:min-length 3}) 2))))))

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
    (is (= :and (first (wrap-props :string {:pred #(not (str/blank? %))})))))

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
    (is (some? (wrap-props :string {:max 50}))))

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

  (testing "kind enforcement for new props"
    (is (thrown? ExceptionInfo (wrap-props :string {:finite true})))
    (is (thrown? ExceptionInfo (wrap-props :int {:blank true})))))

(deftest wrap-props-new-props-test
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
      (is (= "must be a valid email" (:schemallic/message (second schema)))))))

(testing "kind enforcement for new props"
  (is (thrown? ExceptionInfo (wrap-props :string {:finite true})))
  (is (thrown? ExceptionInfo (wrap-props :int {:blank true}))))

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

(deftest merge-type-props-test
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
      (is (= {:min 1} (second (second result))))))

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
      (is (= {:min 1} (second (second result))))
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

(deftest with-props-test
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

(deftest resolve-props-source-test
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

(deftest extract-all-props-test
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
      (is (= 'int v-to-convert))))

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
      (is is-nested)))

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
