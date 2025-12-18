(ns schemallic.helpers.defn-macro-test
  (:require [clojure.test :refer [deftest is testing]]
            [schemallic.helpers.runtime-validation :refer [parse-args]]))

(deftest parse-args-test
  (testing "Empty argument vector"
    (is (= [] (parse-args []))))

  (testing "Single typed argument"
    (is (= [{:name 'x :type 's/Int}]
           (parse-args '[x :- s/Int]))))

  (testing "Multiple typed arguments"
    (is (= [{:name 'x :type 's/Int}
            {:name 'y :type 's/Str}]
           (parse-args '[x :- s/Int y :- s/Str]))))

  (testing "Complex type annotations"
    (is (= [{:name 'user :type '{:id s/Int :name s/Str}}
            {:name 'count :type 's/Int}]
           (parse-args '[user :- {:id s/Int :name s/Str} count :- s/Int]))))

  (testing "Nested collection types"
    (is (= [{:name 'items :type '[s/Str]}
            {:name 'scores :type '{s/Keyword s/Int}}]
           (parse-args '[items :- [s/Str] scores :- {s/Keyword s/Int}]))))

  (testing "Invalid argument vectors - incomplete triplets"
    (is (= [] (parse-args '[x])))
    (is (= [] (parse-args '[x :-])))
    (is (= [{:name 'x :type 's/Int}]
           (parse-args '[x :- s/Int y])))
    (is (= [{:name 'x :type 's/Int}]
           (parse-args '[x :- s/Int y :-]))))

  (testing "Malformed arrows - skips invalid entries"
    (is (= [{:name 'y :type 's/Str}]
           (parse-args '[x -> s/Int y :- s/Str])))
    (is (= [{:name 'z :type 's/Bool}]
           (parse-args '[x s/Int y -> s/Str z :- s/Bool]))))

  (testing "Mixed valid and invalid patterns"
    (is (= [{:name 'a :type 's/Int}
            {:name 'd :type 's/Bool}]
           (parse-args '[a :- s/Int b c d :- s/Bool]))))

  (testing "Namespace-qualified types"
    (is (= [{:name 'config :type 'my.ns/Config}]
           (parse-args '[config :- my.ns/Config]))))

  (testing "Keyword and symbol names"
    (is (= [{:name 'some-var :type 's/Str}
            {:name 'other_var :type 's/Int}]
           (parse-args '[some-var :- s/Str other_var :- s/Int])))))