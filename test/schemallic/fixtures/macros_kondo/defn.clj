(ns schemallic.fixtures.macros-kondo.defn
  (:require
   [schemallic.core :as s]))

;; s/defn body literals
(s/defn single-arity-vector-body :- s/Any
  [x :- s/Any]
  [:value :- x])

(s/defn single-arity-map-body :- s/Any
  [x :- s/Int]
  {:as x})

(s/defn multi-arity-vector-body :- s/Any
  ([x :- s/Any] [:value :- x]))

(s/defn multi-arity-map-body :- s/Any
  ([x :- s/Int] {:as x}))

;; s/defn destructuring arguments
(s/defn map-destructuring-arg-body-map :- s/Any
  [{:keys [x] :as m} :- s/Any]
  {:as x :m m})

(s/defn multi-arity-map-destructuring-arg-body-vector :- s/Any
  ([{:keys [x] :as m} :- s/Any]
   [:value :- x :m m]))

;; s/defn docstrings after return annotations
(s/defn docstring-after-return :- s/Int
  "Returns the argument"
  [x :- s/Int]
  x)

(s/defn ^{:doc {:summary "Metadata plus docstring after return"}}
  metadata-docstring-after-return :- s/Int
  "Returns the argument"
  [x :- s/Int]
  x)
