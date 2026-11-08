(ns schemallic.fixtures.fn-schemas.valid-data)

;; single-arity inputs and outputs
(def int->str-input 42)
(def int->str-output "42")

(def str+int->bool-input ["abc" 3])
(def str+int->bool-output true)

(def str->str-input "hi")
(def str->str-output "HI")

(def int+int->int-input [1 2])
(def int+int->int-output 3)

(def bool->keyword-input true)
(def bool->keyword-output :yes)

;; multi-arity inputs and outputs, one arity per row
(def multi-str-str-input1 "hi")
(def multi-str-str-output1 "HI")

(def multi-str-str-input2 ["hi" 1])
(def multi-str-str-output2 "hi2")

(def multi-int-int-input1 [1 2])
(def multi-int-int-output1 3)

(def multi-int-int-input2 "x")
(def multi-int-int-output2 "X")
