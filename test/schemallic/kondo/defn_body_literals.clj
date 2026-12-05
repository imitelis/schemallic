(ns schemallic.kondo.defn-body-literals
  (:require
   [schemallic.core :as s]))

(s/defn single-arity-vector-body :- s/Any
  [x :- s/Any]
  [:value :- x])

(s/defn multi-arity-vector-body :- s/Any
  ([x :- s/Any] [:value :- x]))

(s/defn multi-arity-annotated-map-body :- s/Any
  ([x :- s/Int] {:as x}))
