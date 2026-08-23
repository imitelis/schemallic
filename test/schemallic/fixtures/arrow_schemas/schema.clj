(ns schemallic.fixtures.arrow-schemas.schema
  (:require [schema.core]))

;; Single-arity schema forms (macro forms as quoted data)
(def int->str        '(schemallic.core/=> schema.core/Str schema.core/Int))
(def str+int->bool   '(schemallic.core/=> schema.core/Bool schema.core/Str schema.core/Int))
(def str->str        '(schemallic.core/=> schema.core/Str schema.core/Str))
(def int+int->int    '(schemallic.core/=> schema.core/Int schema.core/Int schema.core/Int))
(def bool->keyword   '(schemallic.core/=> schema.core/Keyword schema.core/Bool))

;; Multi-arity schema forms
(def multi-str-str   '(schemallic.core/=> (=> schema.core/Str schema.core/Str) (=> schema.core/Str schema.core/Str schema.core/Int)))
(def multi-int-int   '(schemallic.core/=> (=> schema.core/Int schema.core/Int schema.core/Int) (=> schema.core/Str schema.core/Str)))

(def single-arity-forms
  {:int->str       int->str
   :str+int->bool  str+int->bool
   :str->str       str->str
   :int+int->int   int+int->int
   :bool->keyword  bool->keyword})

(def multi-arity-forms
  {:multi-str-str multi-str-str
   :multi-int-int multi-int-int})