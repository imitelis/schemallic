(ns schemallic.unit.internals.defn-macro.parse-test
  (:require
   [clojure.test :refer [deftest is testing use-fixtures]]
   [schema.core :as s]
   [schemallic.internals.defn-macro.parse :refer [parse-args-type
                                                   parse-defn-args
                                                   parse-return-type
                                                   rest-arg-spec
                                                   typed-arg-spec]]
   [schemallic.types.schema :refer [DefnArgs]]))

(use-fixtures :once (fn [f]
                      (binding [*err* (java.io.StringWriter.)]
                        (f))))

(deftest rest-arg-spec-test
  (testing "annotated rest symbol"
    (is (= ['() {:rest true :sym 'xs :schema 's/Int}]
           (rest-arg-spec '(xs :- s/Int)))))

  (testing "annotated rest destructuring"
    (let [[tail spec] (rest-arg-spec '({:keys [a]} :- {:a s/Int} z :- s/Int))]
      (is (= '(z :- s/Int) tail))
      (is (= true (:rest spec)))
      (is (= '{:keys [a]} (:destructuring spec)))
      (is (= '{:a s/Int} (:schema spec)))
      (is (re-matches #"rest__\d+" (name (:temp-sym spec)))))))

(deftest rest-arg-spec-edge-test
  (testing "unannotated rest symbol"
    (is (= ['() {:rest true :sym 'xs}]
           (rest-arg-spec '(xs)))))

  (testing "unannotated rest destructuring"
    (let [[tail spec] (rest-arg-spec '({:keys [a]} y))]
      (is (= '(y) tail))
      (is (= true (:rest spec)))
      (is (= '{:keys [a]} (:destructuring spec)))
      (is (re-matches #"rest__\d+" (name (:temp-sym spec))))))

  (testing "unrecognized rest suffix returns nil"
    (is (nil? (rest-arg-spec '(1 2))))))

(deftest typed-arg-spec-test
  (testing "simple typed argument"
    (is (= {:sym 'x :schema 's/Int}
           (typed-arg-spec 'x 's/Int))))

  (testing "destructured typed argument"
    (let [spec (typed-arg-spec '{:keys [a]} '{:a s/Int})]
      (is (= '{:keys [a]} (:destructuring spec)))
      (is (= '{:a s/Int} (:schema spec)))
      (is (re-matches #"arg__\d+" (name (:temp-sym spec)))))))

(deftest typed-arg-spec-edge-test
  (testing "vector destructuring"
    (let [spec (typed-arg-spec '[x y] '[s/Int s/Int])]
      (is (= '[x y] (:destructuring spec)))
      (is (= '[s/Int s/Int] (:schema spec)))
      (is (re-matches #"arg__\d+" (name (:temp-sym spec))))))

  (testing "qualified symbols stay simple"
    (is (= {:sym 'my.ns/x :schema 'my.ns/Type}
           (typed-arg-spec 'my.ns/x 'my.ns/Type)))))

(deftest parse-args-type-test
  (testing "empty argument vector"
    (is (= [] (parse-args-type [])))))

(deftest parse-args-type-single-arg-test
  (testing "single typed argument"
    (is (= [{:sym 'x :schema 's/Int}]
           (parse-args-type '[x :- s/Int])))))

(deftest parse-args-type-multiple-args-test
  (testing "multiple typed arguments"
    (is (= [{:sym 'x :schema 's/Int} {:sym 'y :schema 's/Str}]
           (parse-args-type '[x :- s/Int y :- s/Str])))))

(deftest parse-args-type-complex-types-test
  (testing "complex type annotations"
    (is (= [{:sym 'user  :schema '{:id s/Int :name s/Str}}
            {:sym 'count :schema 's/Int}]
           (parse-args-type '[user :- {:id s/Int :name s/Str} count :- s/Int])))))

(deftest parse-args-type-nested-collections-test
  (testing "nested collection types"
    (is (= [{:sym 'items  :schema '[s/Str]}
            {:sym 'scores :schema '{s/Keyword s/Int}}]
           (parse-args-type '[items :- [s/Str] scores :- {s/Keyword s/Int}])))))

(deftest parse-args-type-qualified-types-test
  (testing "namespace-qualified types"
    (is (= [{:sym 'config :schema 'my.ns/Config}]
           (parse-args-type '[config :- my.ns/Config])))))

(deftest parse-args-type-name-patterns-test
  (testing "keyword and symbol names"
    (is (= [{:sym 'some-var :schema 's/Str}
            {:sym 'other_var :schema 's/Int}]
           (parse-args-type '[some-var :- s/Str other_var :- s/Int]))))
  (testing "malformed arrows"
    (is (= [{:sym 'y :schema 's/Str}]
           (parse-args-type '[x -> s/Int y :- s/Str]))))
  (testing "mixed valid and invalid patterns"
    (is (= [{:sym 'a :schema 's/Int} {:sym 'd :schema 's/Bool}]
           (parse-args-type '[a :- s/Int b c d :- s/Bool])))))

(deftest parse-args-type-metadata-and-empty-values-test
  (testing "arguments with metadata"
    (is (= [{:sym 'x :schema 's/Int}]
           (parse-args-type '[^:meta x :- s/Int]))))
  (testing "nil and empty collections"
    (is (= [{:sym 'x :schema 'nil}
            {:sym 'y :schema '[]}
            {:sym 'z :schema '#{}}]
           (parse-args-type '[x :- nil y :- [] z :- #{}]))))
  (testing "unannotated rest argument"
    (is (= [{:sym 'x :schema 's/Int} {:rest true :sym 'xs}]
           (parse-args-type '[x :- s/Int & xs])))))

(deftest parse-return-type-test
  (testing "return type present"
    (is (= [:int '([a :- :int] (+ a 1))]
           (parse-return-type '(:- :int [a :- :int] (+ a 1))))))
  (testing "return type absent"
    (is (= [nil '([a :- :int] (+ a 1))]
           (parse-return-type '([a :- :int] (+ a 1))))))
  (testing "empty args"
    (is (= [nil '()]
           (parse-return-type '())))))

(deftest parse-return-type-non-first-arrow-test
  (testing "ignore :- in non-first position"
    (is (= [nil '([:- :int] (inc 2))]
           (parse-return-type '([:- :int] (inc 2))))))
  (testing "preserve original args"
    (is (= [nil '([x y] (* x y))]
           (parse-return-type '([x y] (* x y))))))
  (testing "multiple docstrings"
    (is (= [nil '("first-doc" "second-doc" [x] (+ x 1))]
           (parse-return-type '("first-doc" "second-doc" [x] (+ x 1)))))))

(deftest parse-return-type-complex-forms-test
  (testing "return type with docstring and complex forms"
    (is (= ['ComplexType
            '("A complex function" [a b c] (complex-operation a b c) (finalize-result))]
           (parse-return-type
            '(:- ComplexType "A complex function" [a b c] (complex-operation a b c) (finalize-result))))))
  (testing "nested data structures"
    (is (= ['{:user {:id s/Int} :meta s/Any}
            '([user-data] {:user user-data :meta {}})]
           (parse-return-type
            '(:- {:user {:id s/Int} :meta s/Any} [user-data] {:user user-data :meta {}})))))

  (testing "vector return types"
    (is (= ['[s/Str] '([items] (map str items))]
           (parse-return-type '(:- [s/Str] [items] (map str items)))))))

(deftest parse-return-type-qualified-and-minimal-test
  (testing "qualified symbol return types"
    (is (= ['my.ns/CustomType '([data] (my.ns/transform data))]
           (parse-return-type '(:- my.ns/CustomType [data] (my.ns/transform data)))))
    (testing "edge case only :-"
      (is (= [nil '(:-)]
             (parse-return-type '(:-)))))
    (testing "return type with no remaining forms"
      (is (= ['s/Int '()]
             (parse-return-type '(:- s/Int)))))))

(deftest parse-defn-args-single-arity-test
  (testing "plain single arity without return type or docstring"
    (let [m (parse-defn-args 'add '([x] x))]
      (is (= 'add (:name m)))
      (is (nil? (:sym-meta m)))
      (is (nil? (:doc m)))
      (is (nil? (:return-type m)))
      (is (= [{:arg-vec '[x] :specs [] :body '(x)}] (:arities m)))))

  (testing "typed return with annotated args"
    (let [m (parse-defn-args 'add '(:- s/Int [x :- s/Int] (+ x 1)))]
      (is (= 's/Int (:return-type m)))
      (is (= '[x :- s/Int] (:arg-vec (first (:arities m)))))
      (is (= [{:sym 'x :schema 's/Int}] (:specs (first (:arities m)))))
      (is (= '((+ x 1)) (:body (first (:arities m)))))))

  (testing "docstring only"
    (let [m (parse-defn-args 'add '("Adds one" [x] x))]
      (is (= "Adds one" (:doc m)))
      (is (nil? (:return-type m)))))

  (testing "return type with docstring"
    (let [m (parse-defn-args 'add '(:- s/Int "Adds one" [x :- s/Int] (+ x 1)))]
      (is (= "Adds one" (:doc m)))
      (is (= 's/Int (:return-type m))))))

(deftest parse-defn-args-multi-arity-test
  (testing "multi-arity with return type"
    (let [m (parse-defn-args 'greet '(:- s/Str ([x] (str "Hi " x)) ([x y] (str x y))))]
      (is (= 2 (count (:arities m))))
      (is (= ['[x] '[x y]] (mapv :arg-vec (:arities m)))))

    (testing "multi-arity with docstring"
      (let [m (parse-defn-args 'greet '("Greets" ([x] (str "Hi " x)) ([x y] (str x y))))]
        (is (= "Greets" (:doc m)))
        (is (= 2 (count (:arities m))))))))

(deftest parse-defn-args-specs-test
  (testing "destructured and rest args parse into specs"
    (let [m (parse-defn-args 'f '([{:keys [a]} :- {:a s/Int} & xs :- [s/Int]] (str a)))]
      (is (= [{:destructuring '{:keys [a]} :schema '{:a s/Int}}
              {:rest true :sym 'xs :schema '[s/Int]}]
             (mapv #(dissoc % :temp-sym) (:specs (first (:arities m)))))
          "expect destructured + rest specs")))

  (testing "unannotated rest arg has no :schema"
    (let [m (parse-defn-args 'f '([x :- s/Int & xs] (reduce + x xs)))]
      (is (= [{:sym 'x :schema 's/Int} {:rest true :sym 'xs}]
             (:specs (first (:arities m)))))))

  (testing "untyped args produce empty specs"
    (let [m (parse-defn-args 'f '([x] x))]
      (is (= [] (:specs (first (:arities m))))))))

(deftest parse-defn-args-metadata-test
  (testing "metadata on the name symbol is preserved"
    (let [m (parse-defn-args (with-meta 'add {:doc {:type :fn}})
                             '(:- s/Int [x :- s/Int] x))]
      (is (= {:doc {:type :fn}} (:sym-meta m)))
      (is (= {:doc {:type :fn}} (meta (:name m)))))))

(deftest parse-defn-args-conforms-test
  (testing "every supported shape conforms to DefnArgs"
    (doseq [[desc args] [["plain single arity" '([x] x)]
                         ["docstring only" '("doc" [x] x)]
                         ["typed return" '(:- s/Int [x :- s/Int] (+ x 1))]
                         ["typed return + docstring" '(:- s/Int "doc" [x :- s/Int] (+ x 1))]
                         ["multi-arity" '(:- s/Str ([x :- s/Str] x)
                                             ([x :- s/Str y :- s/Str] (str x y)))]
                         ["destructured arg" '([{:keys [a]} :- {:a s/Int}] (str a))]
                         ["rest arg" '([x :- s/Int & xs :- [s/Int]] (reduce + x xs))]
                         ["unannotated rest arg" '([x :- s/Int & xs] (reduce + x xs))]]]
      (let [m (parse-defn-args 'f args)]
        (is (= m (s/validate DefnArgs m))
            (str desc " should conform to DefnArgs"))))))
