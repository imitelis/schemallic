(ns schemallic.helpers.defn-parse-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.defn-parse :refer [parse-args-type parse-return-type]]))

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