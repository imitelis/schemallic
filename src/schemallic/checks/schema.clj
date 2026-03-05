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

(s/defn valid-element? :- s/Bool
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

(s/defn atomic-value? :- s/Bool
  "Returns true if `v` is an atomic EDN value.
   
   Atomic values include:
   - primitive types: string, integer, float, number, boolean
   - Clojure identifiers: keyword, symbol
   - other EDN atomic types: UUID, instants, sets, or nil
   
   Returns false for collections like vectors, maps, or lists."
  [v :- SchemaObject]
  (and (not (coll? v))
       (or (string? v)
           (integer? v)
           (float? v)
           (number? v)
           (boolean? v)
           (keyword? v)
           (symbol? v)
           (uuid? v)
           (inst? v)
           (nil? v))))

(s/defn bare-function? :- s/Bool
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
  (and (vector? s) (every? valid-element? s)))