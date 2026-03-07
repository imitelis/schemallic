(ns schemallic.checks.schema
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SchemaObject SchemaPrimitives]])
  (:import
   [java.util.regex Pattern]
   [schema.core Schema]))

(s/defn schema-primitive? :- s/Bool
  "Checks if a value is a schema.core primitive type.
   
   Recognizes types like s/Str, s/Int, s/Num, s/Bool, s/Keyword, s/Symbol, s/Uuid, and s/Inst.
   Used to identify elements that can be directly mapped to Malli primitives."
  [s :- SchemaObject]
  (contains? SchemaPrimitives s))

(s/defn schema-element? :- s/Bool
  "Checks if an element is valid for Schema vector conversion.
   
   Returns true for keywords, collections, regex patterns, and Schema primitives.
   Used to determine if a vector should be converted to Malli tuple or vector schema."
  [e :- SchemaObject]
  (or (keyword? e)
      (vector? e)
      (map? e)
      (instance? Pattern e)
      (symbol? e)
      (schema-primitive? e)))

(s/defn raw-function? :- s/Bool
  "True if schema is a plain function (not a Schema wrapper)"
  [s :- SchemaObject]
  (and (fn? s) (not (instance? Schema s))))

(s/defn single-element-set? :- s/Bool
  "True if schema is a set with exactly one element"
  [s :- SchemaObject]
  (and (set? s) (= 1 (count s))))

(s/defn valid-schema-vector? :- s/Bool
  "True if schema is a vector where all elements are valid schema elements"
  [s :- SchemaObject]
  (and (vector? s) (every? schema-element? s)))