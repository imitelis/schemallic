(ns schemallic.fixtures.macros-kondo.fn-schema
  (:require
   [schemallic.core :as s]))

;; s/=> single and multi arity
(s/def add-fn (s/=> s/Int s/Int s/Int))

(s/def parse-fn
  (s/=> (=> s/Str s/Str)
        (=> s/Str s/Str s/Str)))
