(ns schemallic.fixtures.kondo.core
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

;; s/def docstrings and type annotations
(s/def username :- s/Str
  "john")

(s/def config "A config" :- {:port s/Int}
  {:port 3000})

;; s/=> single and multi arity
(s/def add-fn (s/=> s/Int s/Int s/Int))

(s/def parse-fn
  (s/=> (=> s/Str s/Str)
        (=> s/Str s/Str s/Str)))
