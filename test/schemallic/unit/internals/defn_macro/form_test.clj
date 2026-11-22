(ns schemallic.unit.internals.defn-macro.form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.defn-macro.form :refer [apply-optional-recursive
                                                  argument-validation-check-form
                                                  arg-validation-form
                                                  destructure-let-form
                                                  nested-destructuring-for-key
                                                  normalize-arities-form
                                                  or-keys-from-destructuring
                                                  rest-argument-value-form
                                                  return-validation-form]]
   [schemallic.unit.internals.aux.defn-macro.form :refer [assert-keys-in-form
                                                          contains-node?]]))

(deftest nested-destructuring-for-key-test
  (testing "nested map in :keys"
    (is (= '{:keys [street city]}
           (nested-destructuring-for-key '{:keys [address] address {:keys [street city]}}
                                         :address)))))

(deftest nested-destructuring-for-key-vector-test
  (testing "nested vector in :keys"
    (is (= '[x y]
           (nested-destructuring-for-key '{:keys [coords] coords [x y]}
                                         :coords)))))

(deftest nested-destructuring-for-key-not-found-test
  (testing "key not found"
    (is (nil? (nested-destructuring-for-key '{:keys [a]} :b)))))

(deftest nested-destructuring-for-key-syms-test
  (testing "nested :syms"
    (is (= '{:keys [street]}
           (nested-destructuring-for-key '{:syms [addr] addr {:keys [street]}}
                                         :addr)))))

(deftest nested-destructuring-for-key-non-map-test
  (testing "nil for non-map"
    (is (nil? (nested-destructuring-for-key '[x y] :x)))))

(deftest nested-destructuring-for-key-strs-test
  (testing "nested :strs"
    (is (= '{:keys [street]}
           (nested-destructuring-for-key '{:strs [addr] addr {:keys [street]}}
                                         :addr)))))

(deftest nested-destructuring-for-key-explicit-map-test
  (testing "explicit binding with nested map as binding name"
    (is (= '{:keys [street]}
           (nested-destructuring-for-key '{{:keys [street]} :address} :address)))))

(deftest nested-destructuring-for-key-syms-vector-test
  (testing "nested vector under :syms"
    (is (= '[x y]
           (nested-destructuring-for-key '{:syms [coords] coords [x y]}
                                         :coords)))))

(deftest or-keys-from-destructuring-test
  (testing "basic :or"
    (is (= #{:greeting}
           (or-keys-from-destructuring '{:keys [name greeting] :or {greeting "Hello"}})))))

(deftest or-keys-from-destructuring-no-or-test
  (testing "no :or returns nil"
    (is (nil? (or-keys-from-destructuring '{:keys [name]}))))
  (testing "nil for non-map"
    (is (nil? (or-keys-from-destructuring '[x y]))))
  (testing "empty map returns nil"
    (is (nil? (or-keys-from-destructuring {})))))

(deftest or-keys-from-destructuring-strs-test
  (testing ":strs + :or"
    (is (= #{"age"}
           (or-keys-from-destructuring '{:strs [name age] :or {age 0}})))))

(deftest or-keys-from-destructuring-syms-test
  (testing ":syms + :or"
    (is (= #{'age}
           (or-keys-from-destructuring '{:syms [name age] :or {age 0}})))))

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
                result)))))

(deftest apply-optional-recursive-nested-test
  (testing "nested maps recursive optional"
    (let [result (apply-optional-recursive
                  '{:keys [name] {:keys [zip]} :address :or {zip "00000"}}
                  '{:name s/Str :address {:street s/Str :zip s/Str}})]
      (is (= :map (first result)))
      (is (some #(and (vector? %) (= :address (first %))
                      (vector? (second %)) (= :map (first (second %))))
                result)))))

(deftest apply-optional-recursive-non-map-test
  (testing "non-map schema passthrough"
    (is (= 's/Str
           (apply-optional-recursive '{:keys [a]} 's/Str)))))

(deftest apply-optional-recursive-map-of-test
  (testing "map-of schema passthrough"
    (is (= '{s/Keyword s/Any}
           (apply-optional-recursive '{:keys [a]} '{s/Keyword s/Any})))))

(deftest apply-optional-recursive-multiple-or-keys-test
  (testing "multiple :or keys are all marked optional"
    (let [result (apply-optional-recursive
                  '{:keys [name greeting salutation]
                    :or {greeting "Hi" salutation "Hey"}}
                  '{:name s/Str :greeting s/Str :salutation s/Str})]
      (is (= :map (first result)))
      (is (= 4 (count result)))
      (is (= 2 (count (filter #(and (vector? %) (map? (second %))) result)))))))

(deftest apply-optional-recursive-missing-nested-form-test
  (testing "nested map schema with no matching nested destructuring"
    (let [result (apply-optional-recursive
                  '{:keys [a]}
                  '{:a {:x s/Int}})]
      (is (= :map (first result)))
      (is (= 2 (count result)))
      (is (= 'schemallic.converter.protocol/convert
             (first (second (second result))))))))

(deftest apply-optional-recursive-keyword-schema-test
  (testing "keyword schema passes through"
    (is (= :int (apply-optional-recursive '{:keys [a]} :int)))))

(deftest apply-optional-recursive-empty-schema-test
  (testing "empty map schema"
    (is (= [:map] (apply-optional-recursive '{:keys [a]} {})))))

(deftest normalize-arities-form-test
  (testing "basic behavior"
    (is (= [['[a b] '(+ a b)]]
           (normalize-arities-form '([a b] (+ a b)))))
    (is (= ['([a] (inc a))
            '([a b] (+ a b))]
           (normalize-arities-form '("doc" ([a] (inc a)) ([a b] (+ a b))))))))

(deftest normalize-arities-form-edge-cases-test
  (testing "edge cases"
    (is (= [] (normalize-arities-form [])))
    (is (= [["docstring only"]]
           (normalize-arities-form ["docstring only"])))
    (is (= [['[x] 'x]]
           (normalize-arities-form '("doc" [x] x))))))

(deftest normalize-arities-form-multi-arity-no-docstring-test
  (testing "multi-arity without docstring"
    (is (= ['([a] (inc a)) '([a b] (+ a b))]
           (normalize-arities-form '(([a] (inc a)) ([a b] (+ a b))))))))

(deftest normalize-arities-form-mixed-shape-test
  (testing "mixed list and vector forms are wrapped"
    (is (= ['(([a] (inc a)) [b] (inc b))]
           (normalize-arities-form '(([a] (inc a)) [b] (inc b)))))))

(deftest rest-argument-value-form-test
  (testing "map destructuring normalizes rest values to a map"
    (is (= '(clojure.core/apply clojure.core/hash-map xs)
           (rest-argument-value-form {:destructuring '{:keys [a]}} 'xs))))

  (testing "vector destructuring normalizes rest values to a vector"
    (is (= '(clojure.core/vec xs)
           (rest-argument-value-form {:destructuring '[a b]} 'xs)))))

(deftest rest-argument-value-form-edge-test
  (testing "plain rest args normalize to a vector"
    (is (= '(clojure.core/vec xs)
           (rest-argument-value-form {} 'xs))))

  (testing "non-map destructuring normalizes to a vector"
    (is (= '(clojure.core/vec xs)
           (rest-argument-value-form {:destructuring 'foo} 'xs)))))

(deftest argument-validation-check-form-test
  (let [form (argument-validation-check-form 'MySchema 'x 'x 'MySchema)]
    (testing "basic structure"
      (is (= 'clojure.core/when-not (first form)))
      (doseq [sym ['malli.core/validate 'malli.core/explain 'schemallic.error.core/raise]]
        (is (contains-node? form sym))))

    (testing "argument and error metadata"
      (is (contains-node? form 'x))
      (is (contains-node? form 'MySchema))
      (assert-keys-in-form form [:argument :value :expected-type :malli-schema :explanation]))))

(deftest argument-validation-check-form-normalized-value-test
  (let [form (argument-validation-check-form 'MySchema '(clojure.core/vec ys) 'xs 'MySchema)]
    (testing "uses the supplied value form"
      (is (contains-node? form 'clojure.core/vec))
      (is (contains-node? form 'ys)))

    (testing "keeps the original argument symbol in error metadata"
      (is (contains-node? form 'xs))
      (assert-keys-in-form form [:argument :value :expected-type :malli-schema :explanation]))))

(deftest arg-validation-form-test
  (let [form (arg-validation-form {:sym 'x :schema 'MySchema})]
    (testing "basic structure"
      (is (= 'clojure.core/when-not (first form)))
      (doseq [sym ['malli.core/validate 'schemallic.error.core/raise]]
        (is (contains-node? form sym))))

    (testing "argument usage"
      (doseq [sym ['x 'MySchema]]
        (is (contains-node? form sym))))

    (testing "error metadata"
      (assert-keys-in-form form [:argument :value :expected-type :malli-schema :explanation]))))

(deftest arg-validation-form-nested-map-arg-test
  (testing "map-valued argument"
    (let [form (arg-validation-form {:sym 'complex-arg :schema '{:user {:id s/Int}}})]
      (is (contains-node? form 'complex-arg)))))

(deftest arg-validation-form-qualified-arg-test
  (testing "qualified schema argument"
    (let [form (arg-validation-form {:sym 'user :schema 'my.schemas/UserType})]
      (is (contains-node? form 'user)))))

(deftest arg-validation-form-callable-arg-test
  (testing "callable argument"
    (let [form (arg-validation-form {:sym 'callback :schema '(fn [x] x)})]
      (is (contains-node? form 'callback)))))

(deftest arg-validation-form-collection-arg-test
  (testing "collection schema argument"
    (let [form (arg-validation-form {:sym 'items :schema '[{:id s/Int}]})]
      (is (contains-node? form 'items)))))

(deftest arg-validation-form-kebab-case-arg-test
  (testing "kebab-case argument"
    (let [form (arg-validation-form {:sym 'kebab-case-arg :schema 's/Str})]
      (is (contains-node? form 'kebab-case-arg)))))

(deftest arg-validation-form-dynamic-and-missing-schema-test
  (testing "dynamic var argument"
    (let [form (arg-validation-form {:sym '*dynamic-var* :schema 's/Int})]
      (is (contains-node? form '*dynamic-var*))))
  (testing "nil schema returns nil"
    (is (nil? (arg-validation-form {:sym 'nil-arg :schema nil}))))
  (testing "missing schema returns nil"
    (is (nil? (arg-validation-form {:sym 'no-schema})))))

(deftest return-validation-form-test
  (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]
    (testing "basic structure"
      (is (= 'clojure.core/let (first form)))
      (doseq [sym ['malli.core/validate 'if 'schemallic.error.core/raise]]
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
        (is (contains-node? form 'schemallic.error.core/raise)))))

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
