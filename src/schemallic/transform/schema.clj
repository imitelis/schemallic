(ns schemallic.transform.schema
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SchemaTypes ValidationResult]]))

(s/defn primitive->type :- ValidationResult
  "Maps schema.core primitive types to Malli keywords.
     
   Converts schema.core types like s/Int or s/Str to :int, :string etc.
   Helps bridge schema-based definitions to Malli schemas.
   Returns nil for unrecognized schema types."
  [s :- SchemaTypes]
  (cond
    (= s s/Str) :string
    (= s s/Int) :int
    (= s s/Num) :float
    (= s s/Bool) :boolean
    (= s s/Keyword) :keyword
    (= s s/Symbol) :symbol
    (= s s/Uuid) :uuid
    (= s s/Inst) inst? ;; :time/instant
    (= s s/eq) :eq
    (= s s/Any) :any
    :else nil))