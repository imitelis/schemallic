(ns ^:no-doc schemallic.checks.schema
  "Predicates over schema.core objects and forms.

   Recognizes schema.core primitives, map-of patterns, plain functions,
   single-element sets, valid schema vectors, and FnSchema vectors -- the
   shape checks the converter dispatcher relies on for resolve-type."
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core FnSchema OptionalKey Schema]))

(def ^:private prim-set
  "Set of Schema primitive types that can be directly mapped to Malli primitives"
  #{s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol s/Inst s/Any})

(s/defn map-of-schema? :- s/Bool
  "True if schema represents a map-of pattern: {KeySchema ValueSchema}
   Returns false for maps with optional-key entries (regular Schema maps)."
  [s :- SObject]
  (and (map? s)
       (= 1 (count s))
       (not (keyword? (ffirst s)))
       (not (instance? OptionalKey (ffirst s)))))

(s/defn schema-primitive? :- s/Bool
  "Checks if a value is a schema.core primitive type.
   
   Recognizes types like s/Str, s/Int, s/Num, s/Bool, s/Keyword, s/Symbol, s/Uuid, and s/Inst.
   Used to identify elements that can be directly mapped to Malli primitives."
  [s :- SObject]
  (contains? prim-set s))

(s/defn schema-element? :- s/Bool
  "Checks if an element is valid for Schema vector conversion.
   
   Returns true for keywords, collections, regex patterns, and Schema primitives.
   Used to determine if a vector should be converted to Malli tuple or vector schema."
  [e :- SObject]
  (or (keyword? e)
      (vector? e)
      (map? e)
      (instance? Pattern e)
      (symbol? e)
      (schema-primitive? e)))

(s/defn raw-function? :- s/Bool
  "True if schema is a plain function (not a Schema wrapper)"
  [s :- SObject]
  (and (fn? s) (not (instance? Schema s))))

(s/defn single-element-set? :- s/Bool
  "True if schema is a set with exactly one element"
  [s :- SObject]
  (and (set? s) (= 1 (count s))))

(s/defn valid-schema-vector? :- s/Bool
  "True if schema is a vector where all elements are valid schema elements"
  [s :- SObject]
  (and (vector? s) (every? schema-element? s)))

(s/defn fn-schema-vector? :- s/Bool
  "True if schema is a vector of Schema FnSchema"
  [s :- SObject]
  (and (vector? s) (seq s) (every? #(instance? FnSchema %) s)))
