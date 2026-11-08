(ns schemallic.fixtures.fn-schemas.schema
  (:require
   [schemallic.core :as s :refer [=>]]))

;; single-arity fn schema
(def int->str        (=> s/Str s/Int))
(def str+int->bool   (=> s/Bool s/Str s/Int))
(def str->str        (=> s/Str s/Str))
(def int+int->int    (=> s/Int s/Int s/Int))
(def bool->keyword   (=> s/Keyword s/Bool))

;; multi-arity fn schemas
(def multi-str-str   (=> (=> s/Str s/Str) (=> s/Str s/Str s/Int)))
(def multi-int-int   (=> (=> s/Int s/Int s/Int) (=> s/Str s/Str)))
