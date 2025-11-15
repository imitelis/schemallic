(ns schemallic.helpers.schema 
  (:require
   [schema.core :as s]) 
  (:import
   [java.util.regex Pattern]))

(defn valid-vector-element?
  [e]
  (or (keyword? e)
      (vector? e)
      (map? e)
      (instance? Pattern e)
      (= e s/Str)
      (= e s/Int)
      (= e s/Num)
      (= e s/Bool)
      (= e s/Uuid)
      (= e s/Keyword)
      (= e s/Symbol)))