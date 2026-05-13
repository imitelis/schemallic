(ns schemallic.operator.core
  (:require
   [malli.util :as mu]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.operator.info :refer [schema-info]]
   [schemallic.operator.intersect :refer [schema-intersect]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SInfoMap]]))

(s/defn malli-info :- SInfoMap
  "Generates a comprehensive information map about a given Malli schema, 
   including its validity, structure, keys, types, and behavior by 
   utilizing various helper functions to analyze different aspects of the schema."
  [s :- MObject]
  (schema-info s))

(s/defn malli-extend :- MObject
  "Extends a Malli schema by merging it with another schema, allowing for 
   the combination of their properties and constraints. 
   Takes two Malli schemas and returns a new schema that incorporates 
   the definitions from both."
  [s1 :- MObject
   s2 :- MObject]
  (mu/merge s1 (schema->malli s2)))

(s/defn malli-merge :- MObject
  "Merges two Malli schemas by combining their definitions, allowing for 
   the integration of properties and constraints from both schemas. 
   Takes two Malli schemas and returns a new schema that represents the 
   union of their definitions."
  [s1 :- MObject
   s2 :- MObject]
  (mu/merge s1 s2))

(s/defn malli-intersect :- MObject
  "Intersects two Malli schemas by creating a new schema that represents 
   the common properties and constraints shared between them. 
   Takes two Malli schemas and returns a new schema that captures the 
   intersection of their definitions."
  [s1 :- MObject
   s2 :- MObject]
  (schema-intersect s1 s2))

#_(s/defn schema-patch :- MObject
    "Patches a Prismatic Schema by updating specific fields with new type definitions.
   Takes a base schema map and a patch map, returns the schema with updated field types."
    [base-schema :- s/Schema
     patch :- {s/Keyword s/Schema}]
    (merge base-schema patch))

#_(s/defn malli-patch :- MObject
    "Patches a schema by converting to Malli, then updating specific fields.
     Takes a Prismatic Schema and patch map, returns updated Malli schema."
    [base-schema :- s/Schema
     patch :- {s/Keyword s/Schema}]
    (let [patched-schema (schema-patch base-schema patch)]
      (schema->malli patched-schema)))
