(ns schemallic.ops
  "Schema comparison and analysis operations.

   Provides high-level operations for comparing and combining Schemallic schemas
   after their automatic Schema.core -> Malli conversion. All operations work
   with both Schemallic-defined schemas (via s/def) and plain Clojure maps
   using Schemallic types directly.

   NOTE: All composition operations (extend, merge, intersect, patch) are
   designed for map schemas. Non-map inputs are handled gracefully but with
   limited semantics — see individual function docstrings for details.

   ## Quick Start

   (require '[schemallic.core :as s]
            '[schemallic.ops :as o])

   ;; Define schemas via s/def or as direct maps - both work the same way
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (def UserMap {:id s/Int :name s/Str :email s/Str})

   (o/equal User UserMap)            ; => true
   (o/extend User {:age s/Int})      ; => [:map [:id :int] ... [:age :int]]
   (o/merge UserMap {:id s/Str})     ; => [:map [:id :string] ...]

   ## Functions

   Comparison:
   - equal        ; Strict structural equality comparison
   - equiv        ; Flexible compatibility checking (allows extra fields)

   Composition:
   - extend       ; Add new fields to a schema, ignoring conflicts
   - merge        ; Combine schemas, with precedence for the second
   - intersect    ; Find common fields between schemas
   - patch        ; Recursively update a schema with another (accepts raw data)

   Introspection:
   - info         ; Analyze and introspect schemas

   ## Use Cases

   - API evolution and backward compatibility
   - Schema migration safety validation
   - Request/response compatibility
   - Testing schema relationships"
  (:refer-clojure :exclude [extend merge])
  (:require
   [schema.core :as s]
   [schemallic.comparator.core :refer [malli-equal? malli-equiv?]]
   [schemallic.converter.protocol :as p]
   [schemallic.operator.core :refer [malli-extend malli-info malli-intersect
                                     malli-merge malli-patch]]
   [schemallic.operator.guard :refer [check-not-nil]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SInfoMap SObject]]))

;; Comparison

(s/defn equal :- s/Bool
  "Strict structural equality between schemas.
   
   Compares converted Malli forms for exact match - same fields, types, and structure.
   Order-independent for maps. Handles closed/open map metadata.
   Ensures schemas are normalized before comparison for consistent results.

   ## Examples:

   (s/def User {:id s/Int :name s/Str :email s/Str})
   (o/equal User {:id s/Int :name s/Str :email s/Str})  ; => true
   (o/equal User {:id s/Str :name s/Str :email s/Str})  ; => false

   Args: schema1, schema2
   Returns: Boolean"
  [schema1 :- SObject
   schema2 :- SObject]
  (malli-equal? (p/convert (check-not-nil schema1 :schema1))
                (p/convert (check-not-nil schema2 :schema2))))

(s/defn equiv :- s/Bool
  "Schema compatibility checking.
    
    Returns true if schema1 is compatible with schema2.
    schema2 may have extra fields (subset relationship).

    ## Examples:

    (s/def User {:id s/Int :name s/Str :email s/Str})
    (o/equiv User {:id s/Int :name s/Str :email s/Str :age s/Int})  ; => true
    (o/equiv User {:id s/Int :name s/Str})                          ; => false

    Args: schema1, schema2
    Returns: Boolean"
  [schema1 :- SObject
   schema2 :- SObject]
  (malli-equiv? (p/convert (check-not-nil schema1 :schema1))
                (p/convert (check-not-nil schema2 :schema2))))

;; Composition

(s/defn extend :- MObject
  "Extends a schema with additional fields from another schema.
   
   Adds new keys only -- existing fields are never overwritten.
   For nested maps, extends recursively. For non-map schemas,
   returns the base schema unchanged.

   ## Examples:

   (s/def User {:id s/Int :name s/Str})
   (o/extend User {:age s/Int})
   ;; => [:map [:id :int] [:name :string] [:age :int]]

   (o/extend User {:name s/Bool :age s/Int})  ; :name conflict ignored
   ;; => [:map [:id :int] [:name :string] [:age :int]]

   Args: base-schema, extension-schema
   Returns: New schema with added fields"
  [base-schema :- SObject
   extension-schema :- SObject]
  (malli-extend (p/convert (check-not-nil base-schema :base-schema))
                (p/convert (check-not-nil extension-schema :extension-schema))))

(s/defn merge :- MObject
  "Structural merge of two schemas.
   
   Combines fields from both schemas, with schema2 taking precedence on conflicts.
   Returns schema1 unchanged for non-map inputs.

   ## Examples:

   (s/def User {:id s/Int :name s/Str})
   (o/merge User {:id s/Str :age s/Int})
   ;; => [:map [:id :string] [:name :string] [:age :int]]

   Args: schema1, schema2
   Returns: New schema with merged fields"
  [schema1 :- SObject
   schema2 :- SObject]
  (malli-merge (p/convert (check-not-nil schema1 :schema1))
               (p/convert (check-not-nil schema2 :schema2))))

(s/defn intersect :- MObject
  "Structural intersection of two schemas.
   
   Keeps only fields shared between both schemas, with types from schema2.
   Returns schema1 unchanged for non-map inputs.

   ## Examples:

   (s/def User {:id s/Int :name s/Str :email s/Str})
   (o/intersect User {:id s/Str :age s/Int})
   ;; => [:map [:id :string]]

   Args: schema1, schema2
   Returns: New schema with only shared fields"
  [schema1 :- SObject
   schema2 :- SObject]
  (malli-intersect (p/convert (check-not-nil schema1 :schema1))
                   (p/convert (check-not-nil schema2 :schema2))))

(s/defn patch :- MObject
  "Recursively patches schema1 with the structure and keys from schema2.
   
   Like merge, but works recursively into nested maps.
   Also accepts raw Clojure data (maps, vectors, sets, scalars) as schema2.
   Recurses through schema combinators (:and, :or, :maybe) to reach inner maps.

   ## Examples:

   (s/def User {:id s/Int :name s/Str :email s/Str})

   ;; Patch with another schema
   (o/patch User {:id s/Str :age s/Int})
   ;; => [:map [:id :string] [:name :string] [:email :string] [:age :int]]

   ;; Patch with raw data
   (o/patch User {:id 42 :role :admin})
   ;; => [:map [:id [:= 42]] [:name :string] [:email :string] [:role [:= :admin]]]

   Args: schema1, schema2
   Returns: New schema with schema1 patched by schema2"
  [schema1 :- SObject
   schema2 :- SObject]
  (malli-patch (p/convert (check-not-nil schema1 :schema1))
               (p/convert (check-not-nil schema2 :schema2))))

;; Introspection

(s/defn info :- SInfoMap
  "Schema introspection and analysis.
   
   Returns a normalized description of the schema's structure and types.

   ## Examples:

   (s/def User {:id s/Int :name s/Str :email s/Str})
   (o/info User)
   ;; => {:schema {:valid? true, :closed? false}, ...}

   Args: schema
   Returns: Map with type info and nested structure"
  [schema :- SObject]
  (malli-info (p/convert (check-not-nil schema :schema))))
