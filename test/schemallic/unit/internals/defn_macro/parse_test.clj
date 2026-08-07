(ns schemallic.unit.internals.defn-macro.parse-test
  (:require
   [clojure.test :refer [deftest is testing use-fixtures]]
   [schema.core :as s]
   [schemallic.internals.defn-macro.parse :refer [parse-args-type
                                                  parse-defn-args
                                                  parse-return-type]]
   [schemallic.types.schema :refer [DefnArgs]]))

(use-fixtures :once (fn [f]
                      (binding [*err* (java.io.StringWriter.)]
                        (f))))

(deftest parse-args-type-test
  (doseq [[desc input expected]
          [["empty argument vector"
            []
            []]

           ["single typed argument"
            '[x :- s/Int]
            [{:sym 'x :schema 's/Int}]]

           ["multiple typed arguments"
            '[x :- s/Int y :- s/Str]
            [{:sym 'x :schema 's/Int} {:sym 'y :schema 's/Str}]]

           ["complex type annotations"
            '[user :- {:id s/Int :name s/Str} count :- s/Int]
            [{:sym 'user  :schema '{:id s/Int :name s/Str}}
             {:sym 'count :schema 's/Int}]]

           ["nested collection types"
            '[items :- [s/Str] scores :- {s/Keyword s/Int}]
            [{:sym 'items  :schema '[s/Str]}
             {:sym 'scores :schema '{s/Keyword s/Int}}]]

           ["namespace-qualified types"
            '[config :- my.ns/Config]
            [{:sym 'config :schema 'my.ns/Config}]]

           ["keyword and symbol names"
            '[some-var :- s/Str other_var :- s/Int]
            [{:sym 'some-var :schema 's/Str}
             {:sym 'other_var :schema 's/Int}]]

           ["malformed arrows"
            '[x -> s/Int y :- s/Str]
            [{:sym 'y :schema 's/Str}]]

           ["mixed valid and invalid patterns"
            '[a :- s/Int b c d :- s/Bool]
            [{:sym 'a :schema 's/Int} {:sym 'd :schema 's/Bool}]]

           ["arguments with metadata"
            '[^:meta x :- s/Int]
            [{:sym 'x :schema 's/Int}]]

           ["nil and empty collections"
            '[x :- nil y :- [] z :- #{}]
            [{:sym 'x :schema 'nil}
             {:sym 'y :schema '[]}
             {:sym 'z :schema '#{}}]]]]
    (testing desc
      (is (= expected (parse-args-type input))))))

(deftest parse-return-type-test
  (doseq [[desc input expected]
          [["return type present"
            '(:- :int [a :- :int] (+ a 1))
            [:int '([a :- :int] (+ a 1))]]

           ["return type absent"
            '([a :- :int] (+ a 1))
            [nil '([a :- :int] (+ a 1))]]

           ["empty args"
            '()
            [nil '()]]

           ["single-element args"
            '(:-)
            [nil '(:-)]]

           ["ignore :- in non-first position"
            '([:- :int] (inc 2))
            [nil '([:- :int] (inc 2))]]

           ["preserve original args"
            '([x y] (* x y))
            [nil '([x y] (* x y))]]

           ["multiple docstrings"
            '("first-doc" "second-doc" [x] (+ x 1))
            [nil '("first-doc" "second-doc" [x] (+ x 1))]]

           ["return type with docstring and complex forms"
            '(:- ComplexType "A complex function" [a b c] (complex-operation a b c) (finalize-result))
            ['ComplexType
             '("A complex function" [a b c] (complex-operation a b c) (finalize-result))]]

           ["nested data structures"
            '(:- {:user {:id s/Int} :meta s/Any} [user-data] {:user user-data :meta {}})
            ['{:user {:id s/Int} :meta s/Any}
             '([user-data] {:user user-data :meta {}})]]

           ["vector return types"
            '(:- [s/Str] [items] (map str items))
            ['[s/Str] '([items] (map str items))]]

           ["qualified symbol return types"
            '(:- my.ns/CustomType [data] (my.ns/transform data))
            ['my.ns/CustomType '([data] (my.ns/transform data))]]

           ["edge case only :-"
            '(:-)
            [nil '(:-)]]]]
    (testing desc
      (is (= expected (parse-return-type input))))))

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
      (is (= ['[x] '[x y]] (mapv :arg-vec (:arities m))))))

  (testing "multi-arity with docstring"
    (let [m (parse-defn-args 'greet '("Greets" ([x] (str "Hi " x)) ([x y] (str x y))))]
      (is (= "Greets" (:doc m)))
      (is (= 2 (count (:arities m)))))))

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
