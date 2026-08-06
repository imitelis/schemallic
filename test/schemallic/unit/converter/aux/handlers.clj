(ns schemallic.unit.converter.aux.handlers
  (:require [schema.core :as s]))

(declare RecursiveTree)
(def RecursiveTree
  {:value s/Int
   :children [(s/recursive #'RecursiveTree)]})

(defn schema->malli-kw
  [v]
  (cond (= v s/Str) :string
        (= v s/Int) :int
        (= v s/Bool) :boolean
        (= v s/Keyword) :keyword
        :else v))

(defn make-fn-schema
  [return-type arg-vecs]
  (new schema.core.FnSchema
       return-type
       (mapv (fn [args]
               (mapv (fn [schema]
                       (new schema.core.One schema false "arg"))
                     args))
             arg-vecs)))
