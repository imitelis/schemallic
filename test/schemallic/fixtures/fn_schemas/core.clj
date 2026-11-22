(ns schemallic.fixtures.fn-schemas.core
  (:require
   [schemallic.fixtures.fn-schemas.invalid-data :as id]
   [schemallic.fixtures.fn-schemas.invalid-fn :as inf]
   [schemallic.fixtures.fn-schemas.malli :as m]
   [schemallic.fixtures.fn-schemas.schema :as s]
   [schemallic.fixtures.fn-schemas.valid-data :as vd]
   [schemallic.fixtures.fn-schemas.valid-fn :as vf]))

(def single-arity-sample
  (delay
    [;; Single-arity (C27)
     ;; [label schema malli valid-fn valid-input expected-output invalid-fn invalid-input]
     ["Int->Str" s/int->str m/int->str vf/int->str vd/int->str-input vd/int->str-output inf/int->str id/int->str-input]
     ["Str+Int->Bool" s/str+int->bool m/str+int->bool vf/str+int->bool vd/str+int->bool-input vd/str+int->bool-output inf/str+int->bool id/str+int->bool-input]
     ["Str->Str" s/str->str m/str->str vf/str->str vd/str->str-input vd/str->str-output inf/str->str id/str->str-input]
     ["Int+Int->Int" s/int+int->int m/int+int->int vf/int+int->int vd/int+int->int-input vd/int+int->int-output inf/int+int->int id/int+int->int-input]
     ["Bool->Keyword" s/bool->keyword m/bool->keyword vf/bool->keyword vd/bool->keyword-input vd/bool->keyword-output inf/bool->keyword id/bool->keyword-input]]))

(def multi-arity-sample
  (delay
    [;; Multi-arity (C27)
     ;; [label schema malli valid-fn valid-input expected-output invalid-fn invalid-input]
     ["MultiStrStr1" s/multi-str-str m/multi-str-str vf/multi-str-str1 vd/multi-str-str-input1 vd/multi-str-str-output1 inf/multi-str-str1 id/multi-str-str-input1]
     ["MultiStrStr2" s/multi-str-str m/multi-str-str vf/multi-str-str2 vd/multi-str-str-input2 vd/multi-str-str-output2 inf/multi-str-str2 id/multi-str-str-input2]
     ["MultiIntInt1" s/multi-int-int m/multi-int-int vf/multi-int-int1 vd/multi-int-int-input1 vd/multi-int-int-output1 inf/multi-int-int1 id/multi-int-int-input1]
     ["MultiIntInt2" s/multi-int-int m/multi-int-int vf/multi-int-int2 vd/multi-int-int-input2 vd/multi-int-int-output2 inf/multi-int-int2 id/multi-int-int-input2]]))

;; N/A [macro]: doc/meta/destructuring/recursion belong to s/defn fixtures
