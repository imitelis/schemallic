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
  (:require
   [schemallic.comparer.core :refer [malli-equal? malli-equiv?]]))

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

;; info, merge, extend
