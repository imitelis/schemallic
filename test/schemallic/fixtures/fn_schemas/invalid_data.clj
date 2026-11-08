(ns schemallic.fixtures.fn-schemas.invalid-data)

;; single-arity invalid inputs
(def int->str-input "not-an-int")
(def str+int->bool-input [123 3])
(def str->str-input 123)
(def int+int->int-input ["a" "b"])
(def bool->keyword-input 123)

;; multi-arity invalid inputs, one arity per row
(def multi-str-str-input1 42)
(def multi-str-str-input2 ["hi" "not-an-int"])
(def multi-int-int-input1 ["a" "b"])
(def multi-int-int-input2 42)
