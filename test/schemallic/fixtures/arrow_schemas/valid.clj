(ns schemallic.fixtures.arrow-schemas.valid
  (:require [clojure.string]))

;; Valid functions for each schema
(def arrow-fns
  {:int->str       #(str %)
   :str+int->bool  #(= (count %1) %2)
   :str->str       #(clojure.string/upper-case %)
   :int+int->int   +
   :bool->keyword  #(if % :yes :no)})

;; Valid inputs for each schema
(def arrow-inputs
  {:int->str       42
   :str+int->bool  ["abc" 3]
   :str->str       "hi"
   :int+int->int   [1 2]
   :bool->keyword  true})

;; Expected outputs for each schema
(def arrow-outputs
  {:int->str       "42"
   :str+int->bool  true
   :str->str       "HI"
   :int+int->int   3
   :bool->keyword  :yes})