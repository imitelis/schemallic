(ns schemallic.fixtures.fn-schemas.invalid-fn)

;; single-arity non-function values
(def int->str "not-a-fn")
(def str+int->bool 42)
(def str->str "not-a-fn")
(def int+int->int "not-a-fn")
(def bool->keyword 123)

;; multi-arity non-function values, one arity per row
(def multi-str-str1 "not-a-fn")
(def multi-str-str2 42)
(def multi-int-int1 "not-a-fn")
(def multi-int-int2 42)
