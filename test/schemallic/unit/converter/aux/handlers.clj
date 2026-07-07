(ns schemallic.unit.converter.aux.handlers
  (:require [schema.core :as s]))

(defn schema->malli-kw
  [v]
  (cond (= v s/Str) :string
        (= v s/Int) :int
        (= v s/Bool) :boolean
        (= v s/Keyword) :keyword
        :else v))
