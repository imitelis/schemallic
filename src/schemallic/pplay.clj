(ns schemallic.pplay
  (:require
   [schemallic.core :as s]))

#_(s/def my-var "doc" :- 42 s/Int)

(s/defn ^{:doc {:any :map}} my-fn
  "Docstring for my-fn"
  [x :- s/Int]
  (inc x))

(my-fn 5)
