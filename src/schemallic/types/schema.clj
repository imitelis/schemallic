(ns schemallic.types.schema
  (:require
   [schema.core :as s]))

(def SchemaObj s/Schema)

(def SchemaTypes
  (s/enum s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Inst s/eq s/Any))

(def SchemaTypeResult
  (s/conditional
   #(keyword? %) s/Keyword
   #(fn? %)     s/Any      ;; for the predicates number? uuid? inst?
   #(nil? %)    s/Any))    ;; nil

(def SchemaLiteral
  (s/conditional
   integer? s/Int
   float?   s/Num
   string?  s/Str
   boolean? s/Bool
   keyword? s/Keyword
   symbol?  s/Symbol
   :else    s/Any))