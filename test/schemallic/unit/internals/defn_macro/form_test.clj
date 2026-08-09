(ns schemallic.unit.internals.defn-macro.form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.internals.defn-macro.form :refer [apply-optional-recursive
                                                 arg-validation-form
                                                 destructure-let-form
                                                 nested-destructuring-for-key
                                                 normalize-arities-form
                                                 or-keys-from-destructuring
                                                 return-validation-form
                                                 schema->malli-form]]
   [schemallic.unit.internals.aux.defn-macro.form :refer [assert-keys-in-form
                                                          contains-node?]]))

(deftest nested-destructuring-for-key-test
  (testing "nested map in :keys"
    (is (= '{:keys [street city]}
           (nested-destructuring-for-key '{:keys [address] address {:keys [street city]}}
                                         :address))))
  (testing "nested vector in :keys"
    (is (= '[x y]
           (nested-destructuring-for-key '{:keys [coords] coords [x y]}
                                         :coords))))
  (testing "key not found"
    (is (nil? (nested-destructuring-for-key '{:keys [a]} :b))))
  (testing "nested :syms"
    (is (= '{:keys [street]}
           (nested-destructuring-for-key '{:syms [addr] addr {:keys [street]}}
                                         :addr))))
  (testing "nil for non-map"
    (is (nil? (nested-destructuring-for-key '[x y] :x)))))

(deftest or-keys-from-destructuring-test
  (testing "basic :or"
    (is (= #{:greeting}
           (or-keys-from-destructuring '{:keys [name greeting] :or {greeting "Hello"}}))))
  (testing "no :or returns nil"
    (is (nil? (or-keys-from-destructuring '{:keys [name]}))))
  (testing ":strs + :or"
    (is (= #{"age"}
           (or-keys-from-destructuring '{:strs [name age] :or {age 0}}))))
  (testing ":syms + :or"
    (is (= #{'age}
           (or-keys-from-destructuring '{:syms [name age] :or {age 0}}))))
  (testing "nil for non-map"
    (is (nil? (or-keys-from-destructuring '[x y])))))

(deftest apply-optional-recursive-test
  (testing "single level :or key marked optional"
    (let [result (apply-optional-recursive
                  '{:keys [name greeting] :or {greeting "Hello"}}
                  '{:name s/Str :greeting s/Str})]
      (is (= :map (first result)))
      (is (some #(and (vector? %)
                      (= :greeting (first %))
                      (map? (second %))
                      (true? (:optional (second %))))
                result))))
  (testing "nested maps recursive optional"
    (let [result (apply-optional-recursive
                  '{:keys [name] {:keys [zip]} :address :or {zip "00000"}}
                  '{:name s/Str :address {:street s/Str :zip s/Str}})]
      (is (= :map (first result)))
      (is (some #(and (vector? %) (= :address (first %))
                      (vector? (second %)) (= :map (first (second %))))
                result))))
  (testing "non-map schema passthrough"
    (is (= 's/Str
           (apply-optional-recursive '{:keys [a]} 's/Str))))
  (testing "map-of schema passthrough"
    (is (= '{s/Keyword s/Any}
           (apply-optional-recursive '{:keys [a]} '{s/Keyword s/Any})))))

(deftest normalize-arities-form-test
  (testing "basic behavior"
    (is (= [['[a b] '(+ a b)]]
           (normalize-arities-form '([a b] (+ a b)))))
    (is (= ['([a] (inc a))
            '([a b] (+ a b))]
           (normalize-arities-form '("doc" ([a] (inc a)) ([a b] (+ a b)))))))

  (testing "edge cases"
    (is (= [] (normalize-arities-form [])))
    (is (= [["docstring only"]]
           (normalize-arities-form ["docstring only"])))
    (is (= [['[x] 'x]]
           (normalize-arities-form '("doc" [x] x))))))

(deftest schema->malli-form-test
  (testing "conversion pipeline always present"
    (doseq [schema [s/Int :string {:map "schema"} '[vector-schema] 'CustomType nil {} []]]
      (testing (str "schema: " schema)
        (let [result (schema->malli-form schema)]
          (is (seq? result))
          (is (= schema (second result)))
          (is (contains-node? result 'schemallic.converter.protocol/convert))))))

  (testing "complex schema expressions preserved"
    (doseq [schema ['(s/maybe {:a s/Int})
                    '(s/maybe (s/enum :a :b))
                    'my.custom.schemas/UserProfile]]
      (is (= schema (second (schema->malli-form schema)))))))

(deftest arg-validation-form-test
  (let [form (arg-validation-form {:sym 'x :schema 'MySchema})]
    (testing "basic structure"
      (is (= 'clojure.core/when-not (first form)))
      (doseq [sym ['malli.core/validate 'schemallic.error/raise]]
        (is (contains-node? form sym))))

    (testing "argument usage"
      (doseq [sym ['x 'MySchema]]
        (is (contains-node? form sym))))

    (testing "error metadata"
      (assert-keys-in-form form [:argument :value :expected-type :malli-schema :explanation]))))

(deftest arg-validation-form-edge-cases-test
  (doseq [[sym schema] [['complex-arg '{:user {:id s/Int}}]
                        ['user 'my.schemas/UserType]
                        ['callback '(fn [x] x)]
                        ['items '[{:id s/Int}]]
                        ['kebab-case-arg 's/Str]
                        ['*dynamic-var* 's/Int]]]
    (testing (str "arg: " sym)
      (let [form (arg-validation-form {:sym sym :schema schema})]
        (is (contains-node? form sym)))))
  (testing "nil schema returns nil"
    (is (nil? (arg-validation-form {:sym 'nil-arg :schema nil})))))

(deftest return-validation-form-test
  (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]
    (testing "basic structure"
      (is (= 'clojure.core/let (first form)))
      (doseq [sym ['malli.core/validate 'if 'schemallic.error/raise]]
        (is (contains-node? form sym))))
    (testing "error metadata"
      (assert-keys-in-form form [:function :value :expected-type :malli-schema :explanation]))))

(deftest return-validation-form-edge-cases-test
  (testing "various schemas"
    (doseq [schema ['s/Int '{:result {:status s/Keyword}} '[s/Str] nil]]
      (testing (str "schema: " schema)
        (is (seq? (return-validation-form 'f schema '(42)))))))

  (testing "multiple body expressions preserved"
    (let [form (return-validation-form 'multi-body 's/Int
                                       '((println "log") (inc 1) (+ 2 3)))]
      (doseq [sym ['println 'inc '+]]
        (is (contains-node? form sym)))))

  (testing "function name included in error"
    (let [form (return-validation-form 'test-fn 'TestType '((compute)))]
      (doseq [sym ['test-fn 'TestType]]
        (is (contains-node? form sym))))))

(deftest arg-validation-form-destructuring-test
  (testing "destructuring spec with temp-sym"
    (let [form (arg-validation-form {:destructuring '{:keys [a b]}
                                     :temp-sym 'arg__123
                                     :schema '{:a s/Int :b s/Str}})]
      (testing "uses temp-sym for validation, not destructuring form"
        (is (contains-node? form 'arg__123))
        (is (not (contains-node? form '{:keys [a b]}))))
      (testing "still has malli validate structure"
        (is (contains-node? form 'malli.core/validate))
        (is (contains-node? form 'schemallic.error/raise)))))

  (testing "simple spec with :sym"
    (let [form (arg-validation-form {:sym 'x :schema 's/Int})]
      (is (contains-node? form 'x))
      (is (not (contains-node? form :temp-sym))))))

(deftest destructure-let-form-test
  (testing "wraps body when destructured args present"
    (let [specs [{:sym 'x :schema 's/Int}
                 {:destructuring '{:keys [a]} :temp-sym 'arg__1 :schema '{:a s/Int}}]
          body '((+ x a))
          inner (first (destructure-let-form specs body))]
      (is (= 'clojure.core/let (first inner)))
      (is (vector? (second inner)) "should have binding vector")))

  (testing "returns body unchanged when no destructured args"
    (let [specs [{:sym 'x :schema 's/Int} {:sym 'y :schema 's/Str}]
          body '((str x y))]
      (is (= body (destructure-let-form specs body)))))

  (testing "returns body unchanged when specs empty"
    (let [body '((+ 1 2))]
      (is (= body (destructure-let-form [] body)))))

  (testing "binding vector contains destructuring form and temp-sym"
    (let [specs [{:destructuring '{:keys [a b]}
                  :temp-sym 'arg__42
                  :schema '{:a s/Int :b s/Str}}]
          body '((str a b))
          bindings (second (first (destructure-let-form specs body)))]
      (is (vector? bindings))
      (is (= '{:keys [a b]} (first bindings)))
      (is (= 'arg__42 (second bindings)))))

  (testing "multiple destructured specs create multiple bindings"
    (let [specs [{:destructuring '{:keys [a]} :temp-sym 'arg__1 :schema '{:a s/Int}}
                 {:destructuring '[x y] :temp-sym 'arg__2 :schema '[s/Int s/Int]}]
          body '((+ a x y))
          bindings (second (first (destructure-let-form specs body)))]
      (is (= 4 (count bindings)) "should have 4 elements: 2 destructured-form/temp-sym pairs"))))
