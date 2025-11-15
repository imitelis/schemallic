(ns schemallic.interop.schema
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SchemaTypeResult SchemaTypes]]))

;; Maps schema.core primitive types to Malli keywords  
;; Converts schema.core types like s/Int or s/Str to :int, :string
;; Helps bridge schema-based definitions to Malli schemas
;; Extend this function for custom schema.core types if needed
(s/defn schema->type :- SchemaTypeResult
  [s :- SchemaTypes]
  (cond
    (= s s/Str) :string
    (= s s/Int) :int
    (= s s/Num) number? ;; :float
    (= s s/Bool) :boolean
    (= s s/Keyword) :keyword
    (= s s/Symbol) :symbol
    (= s s/Uuid) uuid? ;; :uuid
    (= s s/Inst) inst? ;; :time/instant
    (= s s/eq) :eq
    (= s s/Any) :any
    :else nil))