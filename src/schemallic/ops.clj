(ns schemallic.ops
  "Schema comparison and analysis operations.

   Provides high-level operations for comparing Schemallic schemas after
   their automatic Schema.core -> Malli conversion.

   ## Quick Start

   (require '[schemallic.core :as s]
            '[schemallic.ops :as o])

   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def CreateUser {:name s/Str :email s/Str})
   (s/def UpdateUser {:name s/Str})

   ;; Structural equality - exact match
   (o/equal User User)                    ; => true
   (o/equal User CreateUser)              ; => false

   ;; Compatibility - subset relationships  
   (o/equiv UpdateUser User)              ; => true (UpdateUser ⊆ User)
   (o/equiv User UpdateUser)              ; => false (missing fields)

   ## Functions

   - equal        ; Strict structural equality comparison
   - equiv        ; Flexible compatibility checking (allows extra fields)

   ## Use Cases

   - API evolution and backward compatibility
   - Schema migration safety validation  
   - Request/response compatibility
   - Testing schema relationships"
  (:refer-clojure :exclude [extend merge])
  (:require
   [schemallic.comparer.core :refer [malli-equal? malli-equiv?]]
   [schemallic.operator.core :refer [malli-extend malli-info malli-intersect
                                     malli-merge]]))

(defn equal
  "Strict structural equality between schemas.
   
   Compares converted Malli forms for exact match - same fields, types, and structure.
   Order-independent for maps. Handles closed/open map metadata.

   Args: schema-a, schema-b (Schemallic-defined schemas)
   Returns: Boolean"
  [schema-a schema-b]
  (malli-equal? schema-a schema-b))

(defn equiv
  "Schema compatibility checking.
   
   Returns true if source-schema is compatible with target-schema.
   Target may have extra fields (subset relationship).
   
   Perfect for API evolution - check if old schemas work with new ones.

   Args: source-schema, target-schema (Schemallic-defined schemas)  
   Returns: Boolean"
  [source-schema target-schema]
  (malli-equiv? source-schema target-schema))

(defn info
  "Schema introspection and analysis.
   
   Returns a normalized description of the schema's structure and types.
   Useful for debugging, documentation, or dynamic schema analysis.

   Args: schema (Schemallic-defined schema)  
   Returns: Map with type info and nested structure"
  [schema]
  (malli-info schema))

(defn extend
  "Extends a schema with additional fields from another schema.
   
   For map schemas, adds new keys and their schemas without modifying existing ones.
   For non-map schemas, returns the original schema unchanged.

   Args: base-schema, extension-schema (Schemallic-defined schemas)  
   Returns: New schema representing the extended structure"
  [base-schema extension-schema]
  (malli-extend base-schema extension-schema))

(defn merge
  "Structural merge of two schemas.
   
   Combines fields from both schemas, with schema-b taking precedence on conflicts.
   Useful for schema composition or creating new schemas from existing ones.

   Args: schema-a, schema-b (Schemallic-defined schemas)  
   Returns: New schema representing the merged structure"
  [schema-a schema-b]
  (malli-merge schema-a schema-b))

(defn intersect
  "Structural intersection of two schemas.
   
   Computes the common structure between two schemas, keeping only shared fields.
   Useful for finding common subsets or validating compatibility.

   Args: schema-a, schema-b (Schemallic-defined schemas)  
   Returns: New schema representing the intersection"
  [schema-a schema-b]
  (malli-intersect schema-a schema-b))
