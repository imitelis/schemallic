(ns schemallic.ops
  "Schema comparison and analysis operations.
  
   Provides high-level operations for comparing Schemallic schemas after
   their automatic Schema.core -> Malli.core conversion.
  
   ## Quick Start
  
   (require '[schemallic.core :as s]
            '[schemallic.ops :as o])
  
   ;; Schemas can be defined using schemallic.core (s/def) or as direct maps.
   ;; Direct maps use Schemallic types (e.g., s/Int, s/Str) but are not wrapped.
  
   ;; Example Schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})  ; Schemallic schema
   (def DirectMap {:id s/Int :name s/Str})            ; Direct map schema
  
   ;; Operations work with both types of schemas:
   (o/equal User DirectMap)                          ; => false
   (o/extend User {:age s/Int})                      ; => [:map ...]
   (o/merge DirectMap {:email s/Str})                ; => [:map ...]
  
   ## Functions
  
   - equal        ; Strict structural equality comparison
   - equiv        ; Flexible compatibility checking (allows extra fields)
   - extend       ; Add fields to a schema
   - merge        ; Combine schemas, with precedence for the second
   - intersect    ; Find common fields between schemas
   - patch        ; Recursively update a schema with another
   - info         ; Analyze and introspect schemas
  
   ## Use Cases
  
   - API evolution and backward compatibility
   - Schema migration safety validation  
   - Request/response compatibility
   - Testing schema relationships"
  (:refer-clojure :exclude [extend merge])
  (:require
   [schemallic.comparer.core :refer [malli-equal? malli-equiv?]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.operator.core :refer [malli-extend malli-info malli-intersect
                                     malli-merge malli-patch]]))

(defn equal
  "Strict structural equality between schemas.
   
   Compares converted Malli forms for exact match - same fields, types, and structure.
   Order-independent for maps. Handles closed/open map metadata.
   Ensures schemas are normalized before comparison for consistent results.

   ## Examples:

   ;; Both schemas are schemallic.core schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def UserB {:id s/Int :name s/Str :email s/Str})
   (o/equal User UserB)
   ;; => true

   ;; Using direct maps
   (def DirectMap {:id s/Int :name s/Str :email s/Str})
   (o/equal DirectMap {:id s/Int :name s/Str :email s/Str})
   ;; => true

   ;; Mixing schemallic.core schemas and direct maps
   (o/equal User DirectMap)
   ;; => true

   (o/equal User {:id s/Str :name s/Str :email s/Str})
   ;; => false

   Args: schema1, schema2 (Schemallic-defined schemas)
   Returns: Boolean"
  [schema1 schema2]
  (malli-equal? (schema->malli schema1) (schema->malli schema2)))

(defn equiv
  "Schema compatibility checking.
   
   Returns true if source-schema is compatible with target-schema.
   Target may have extra fields (subset relationship).
   Normalizes schemas to ensure compatibility checks are consistent.

   ## Examples:

   ;; Both schemas are schemallic.core schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def UserB {:id s/Int :name s/Str :email s/Str :age s/Int})
   (o/equiv User UserB)
   ;; => true

   ;; Using direct maps
   (def DirectMap {:id s/Int :name s/Str})
   (o/equiv DirectMap {:id s/Int :name s/Str :email s/Str})
   ;; => true

   ;; Mixing schemallic.core schemas and direct maps
   (o/equiv User DirectMap)
   ;; => false

   (o/equiv DirectMap User)
   ;; => true

   Args: source-schema, target-schema (Schemallic-defined schemas)  
   Returns: Boolean"
  [source-schema target-schema]
  (malli-equiv? (schema->malli source-schema) (schema->malli target-schema)))

(defn extend
  "Extends a schema with additional fields from another schema.
   
   For map schemas, adds new keys and their schemas without modifying existing ones.
   For non-map schemas, returns the original schema unchanged.
   Ensures both schemas are normalized before extension.

   ## Examples:

   ;; Both schemas are schemallic.core schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def Age {:age s/Int})
   (o/extend User Age)
   ;; => [:map [:id :int] [:name :string] [:email :string] [:age :int]]

   ;; Using direct maps
   (def DirectMap {:id s/Int :name s/Str :email s/Str})
   (o/extend DirectMap {:age s/Int})
   ;; => [:map [:id :int] [:name :string] [:email :string] [:age :int]]

   ;; Mixing schemallic.core schemas and direct maps
   (o/extend User {:age s/Int})
   ;; => [:map [:id :int] [:name :string] [:email :string] [:age :int]]

   (o/extend DirectMap Age)
   ;; => [:map [:id :int] [:name :string] [:email :string] [:age :int]]

   Args: base-schema, extension-schema (Schemallic-defined schema.core notation)
   Returns: New schema representing the extended structure"
  [base-schema extension-schema]
  (malli-extend (schema->malli base-schema) (schema->malli extension-schema)))

(defn merge
  "Structural merge of two schemas.
   
   Combines fields from both schemas, with schema2 taking precedence on conflicts.
   Useful for schema composition or creating new schemas from existing ones.
   Normalizes schemas to ensure consistent merging behavior.

   ## Examples:

   ;; Both schemas are schemallic.core schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def Age {:id s/Str :age s/Int})
   (o/merge User Age)
   ;; => [:map [:id :string] [:name :string] [:email :string] [:age :int]]

   ;; Using direct maps
   (def DirectMap {:id s/Int :name s/Str :email s/Str})
   (o/merge DirectMap {:id s/Str :age s/Int})
   ;; => [:map [:id :string] [:name :string] [:email :string] [:age :int]]

   ;; Mixing schemallic.core schemas and direct maps
   (o/merge User {:id s/Str :age s/Int})
   ;; => [:map [:id :string] [:name :string] [:email :string] [:age :int]]

   (o/merge DirectMap Age)
   ;; => [:map [:id :string] [:name :string] [:email :string] [:age :int]]

   Args: schema1, schema2 (Schemallic-defined schemas)  
   Returns: New schema representing the merged structure"
  [schema1 schema2]
  (malli-merge (schema->malli schema1) (schema->malli schema2)))

(defn intersect
  "Structural intersection of two schemas.
   
   Computes the common structure between two schemas, keeping only shared fields.
   Useful for finding common subsets or validating compatibility.
   Normalizes schemas to ensure accurate intersection results.

   ## Examples:

   ;; Using schemallic.core schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def Age {:id s/Str :age s/Int})
   (o/intersect User Age)
   ;; => [:map [:id :string]]

   ;; Using direct maps
   (def DirectMap {:id s/Int :name s/Str :email s/Str})
   (o/intersect DirectMap {:id s/Str :age s/Int})
   ;; => [:map [:id :string]]

   ;; Mixing schemallic.core schemas and direct maps
   (o/intersect User {:id s/Str :age s/Int})
   ;; => [:map [:id :string]]

   (o/intersect DirectMap Age)
   ;; => [:map [:id :string]]

   Args: schema1, schema2 (Schemallic-defined schemas)  
   Returns: New schema representing the intersection"
  [schema1 schema2]
  (malli-intersect (schema->malli schema1) (schema->malli schema2)))

(defn patch
  "Recursively patches schema1 with the structure and keys from schema2.
     
   Updates or replaces keys in schema1 with those from schema2, working recursively.
   Normalizes schemas to ensure consistent patching behavior.

   ## Examples:

   ;; Both schemas are schemallic.core schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def Patch {:id s/Str :age s/Int})
   (o/patch User Patch)
   ;; => [:map [:id :string] [:name :string] [:email :string] [:age :int]]

   ;; Using direct maps
   (def DirectMap {:id s/Int :name s/Str})
   (o/patch DirectMap {:id s/Str :email s/Str})
   ;; => [:map [:id :string] [:name :string] [:email :string]]

   ;; Mixing schemallic.core schemas and direct maps
   (o/patch User {:id s/Str :age s/Int})
   ;; => [:map [:id :string] [:name :string] [:email :string] [:age :int]]

   (o/patch DirectMap Patch)
   ;; => [:map [:id :string] [:name :string] [:age :int]]

   Args: schema1, schema2 (Schemallic-defined schemas)
   Returns: New schema with schema1 patched by schema2"
  [schema1 schema2]
  (malli-patch (schema->malli schema1) (schema->malli schema2)))

(defn info
  "Schema introspection and analysis.
   
   Returns a normalized description of the schema's structure and types.
   Useful for debugging, documentation, or dynamic schema analysis.
   Normalizes the schema before analysis to ensure accurate results.

   ## Examples:

   ;; Using schemallic.core schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (o/info User)
   ;; => {:schema {:valid? true, :closed? false}, ...}

   ;; Using direct maps
   (def DirectMap {:id s/Int :name s/Str})
   (o/info DirectMap)
   ;; => {:schema {:valid? true, :closed? false}, ...}

   ;; Mixing schemallic.core schemas and direct maps
   (o/info {:id s/Int :name s/Str :email s/Str})
   ;; => {:schema {:valid? true, :closed? false}, ...}

   Args: schema (Schemallic-defined schema.core notation)  
   Returns: Map with type info and nested structure"
  [schema]
  (malli-info (schema->malli schema)))
