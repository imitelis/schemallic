(ns schemallic.interop.schema
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SchemaTypeResult SchemaTypes]]))

(s/defn schema->type :- SchemaTypeResult
  [s :- SchemaTypes]
  "Maps schema.core primitive types to Malli keywords  
   Converts schema.core types like s/Int or s/Str to :int, :string
   Helps bridge schema-based definitions to Malli schemas"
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

;; Add a separate function for predicates
(s/defn schema->predicate [s]
  "Maps Schema primitive types to predicate functions for use in :and schemas."
  (get {s/Str string?
        s/Int int?
        s/Num number?
        s/Bool boolean?
        s/Keyword keyword?
        s/Symbol symbol?
        s/Uuid uuid?
        s/Inst inst?
        s/Any any?} s))