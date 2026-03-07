(ns schemallic.unit.internals.defn-macro.parse-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.defn-macro.parse :refer [parse-args-type parse-return-type]]))

(deftest parse-args-type-test
  (testing "Empty argument vector"
    (is (= [] (parse-args-type []))))

  (testing "Single typed argument"
    (is (= [{:name 'x :type 's/Int}]
           (parse-args-type '[x :- s/Int]))))

  (testing "Multiple typed arguments"
    (is (= [{:name 'x :type 's/Int}
            {:name 'y :type 's/Str}]
           (parse-args-type '[x :- s/Int y :- s/Str]))))

  (testing "Complex type annotations"
    (is (= [{:name 'user :type '{:id s/Int :name s/Str}}
            {:name 'count :type 's/Int}]
           (parse-args-type '[user :- {:id s/Int :name s/Str} count :- s/Int]))))

  (testing "Nested collection types"
    (is (= [{:name 'items :type '[s/Str]}
            {:name 'scores :type '{s/Keyword s/Int}}]
           (parse-args-type '[items :- [s/Str] scores :- {s/Keyword s/Int}]))))

  (testing "Invalid argument vectors - incomplete triplets"
    (is (= [] (parse-args-type '[x])))
    (is (= [] (parse-args-type '[x :-])))
    (is (= [{:name 'x :type 's/Int}]
           (parse-args-type '[x :- s/Int y])))
    (is (= [{:name 'x :type 's/Int}]
           (parse-args-type '[x :- s/Int y :-]))))

  (testing "Malformed arrows - skips invalid entries"
    (is (= [{:name 'y :type 's/Str}]
           (parse-args-type '[x -> s/Int y :- s/Str])))
    (is (= [{:name 'z :type 's/Bool}]
           (parse-args-type '[x s/Int y -> s/Str z :- s/Bool]))))

  (testing "Mixed valid and invalid patterns"
    (is (= [{:name 'a :type 's/Int}
            {:name 'd :type 's/Bool}]
           (parse-args-type '[a :- s/Int b c d :- s/Bool]))))

  (testing "Namespace-qualified types"
    (is (= [{:name 'config :type 'my.ns/Config}]
           (parse-args-type '[config :- my.ns/Config]))))

  (testing "Keyword and symbol names"
    (is (= [{:name 'some-var :type 's/Str}
            {:name 'other_var :type 's/Int}]
           (parse-args-type '[some-var :- s/Str other_var :- s/Int])))))

(deftest parse-return-type-test
  (testing "Extracts return type when :- is present"
    (is (= [:int '([a :- :int] (+ a 1))]
           (parse-return-type '(:- :int [a :- :int] (+ a 1))))))

  (testing "Returns nil return type when :- is absent"
    (is (= [nil '([a :- :int] (+ a 1))]
           (parse-return-type '([a :- :int] (+ a 1))))))

  (testing "Handles empty args"
    (is (= [nil '()]
           (parse-return-type '()))))

  (testing "Handles single-element args"
    (is (= [nil '(:-)]
           (parse-return-type '(:-)))))

  (testing "Ignores :- when not in first position"
    (is (= [nil '([:- :int] (inc 2))]
           (parse-return-type '([:- :int] (inc 2))))))

  (testing "Preserves original args when no return type is present"
    (let [args '([x y] (* x y))]
      (is (= [nil args]
             (parse-return-type args))))))

(deftest parse-return-type-edge-cases-test
  (testing "Multiple docstrings (only first is treated as docstring)"
    (is (= [nil '("first-doc" "second-doc" [x] (+ x 1))]
           (parse-return-type '("first-doc" "second-doc" [x] (+ x 1))))))

  (testing "Return type with docstring and complex forms"
    (is (= ['ComplexType '("A complex function" [a b c] (complex-operation a b c) (finalize-result))]
           (parse-return-type '(:- ComplexType "A complex function" [a b c] (complex-operation a b c) (finalize-result))))))

  (testing "Nested data structures as return types"
    (is (= ['{:user {:id s/Int} :meta s/Any} '([user-data] {:user user-data :meta {}})]
           (parse-return-type '(:- {:user {:id s/Int} :meta s/Any} [user-data] {:user user-data :meta {}})))))

  (testing "Vector return types"
    (is (= ['[s/Str] '([items] (map str items))]
           (parse-return-type '(:- [s/Str] [items] (map str items))))))

  (testing "Qualified symbol return types"
    (is (= ['my.ns/CustomType '([data] (my.ns/transform data))]
           (parse-return-type '(:- my.ns/CustomType [data] (my.ns/transform data))))))

  (testing "Edge case: only :- symbol"
    (is (= [nil '(:-)]
           (parse-return-type '(:-))))))

(deftest parse-args-type-edge-cases-test
  (testing "Arguments with destructuring (parses but may not be supported elsewhere)"
    (is (= [{:name '{:keys [a b]} :type 'MyMap}]
           (parse-args-type '[{:keys [a b]} :- MyMap]))))

  (testing "Very long argument lists"
    (is (= [{:name 'a :type 's/Int}
            {:name 'b :type 's/Str}
            {:name 'c :type 's/Bool}
            {:name 'd :type 's/Keyword}]
           (parse-args-type '[a :- s/Int b :- s/Str c :- s/Bool d :- s/Keyword]))))

  (testing "Mixed arrow symbols (only :- should work)"
    (is (= [{:name 'b :type 's/Str}]
           (parse-args-type '[a -> s/Int b :- s/Str c <- s/Bool]))))

  (testing "Arguments with metadata"
    (is (= [{:name 'x :type 's/Int}]
           (parse-args-type '[^:meta x :- s/Int]))))

  (testing "Nil and empty collections in type position"
    (is (= [{:name 'x :type 'nil}
            {:name 'y :type '[]}
            {:name 'z :type '#{}}]
           (parse-args-type '[x :- nil y :- [] z :- #{}]))))

  (testing "Function types and complex expressions"
    (is (= [{:name 'fn-arg :type '(fn [x] x)}
            {:name 'expr-arg :type '(constantly 42)}]
           (parse-args-type '[fn-arg :- (fn [x] x) expr-arg :- (constantly 42)]))))

  (testing "Argument names that are keywords or other non-symbols (parsed as-is)"
    (is (= [{:name ':keyword :type 's/Str}] (parse-args-type '[:keyword :- s/Str])))  ; Keywords as arg names are parsed
    (is (= [{:name '42 :type 's/Int}] (parse-args-type '[42 :- s/Int]))))      ; Numbers as arg names are parsed

  (testing "Recovery from malformed sections"
    (is (= [{:name 'valid :type 's/Str}]
           (parse-args-type '[invalid-section valid :- s/Str])))))