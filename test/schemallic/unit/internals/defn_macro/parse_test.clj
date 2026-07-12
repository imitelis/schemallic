(ns schemallic.unit.internals.defn-macro.parse-test
  (:require
   [clojure.test :refer [deftest is testing use-fixtures]]
   [schemallic.internals.defn-macro.parse :refer [parse-args-type parse-return-type]]))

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
