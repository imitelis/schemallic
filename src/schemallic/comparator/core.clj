(ns ^:no-doc schemallic.comparator.core
  "Schema comparator: malli-equal? and malli-equiv?.

   Public entry point for comparing Malli schema forms. malli-equal? checks
   strict structural equality, dispatching to the specialized comparator
   namespaces (simple, recursive, loose, function); malli-equiv? is the
   permissive variant allowing extra map keys and enum values."
  (:require
   [schema.core :as s]
   [schemallic.comparator.debug :refer [make-debug-printer]]
   [schemallic.comparator.function :refer [fns-equal?]]
   [schemallic.comparator.loose :refer [enum-schema-equiv? map-schema-equiv?]]
   [schemallic.comparator.recursive :refer [collection-values-equal? map-schema-equal?
                                            regex-schema-equal?]]
   [schemallic.comparator.schema :refer [enum-schema? map-schema? regex-schema?]]
   [schemallic.comparator.simple :refer [enum-schema-equal? regex-equal?
                                         value-equal?]]
   [schemallic.types.malli :refer [MObject]])
  (:import
   [java.util.regex Pattern]))

(s/defn malli-equal? :- s/Bool
  "Compares two Malli schemas for structural equality using Malli vector notation.
     
   Dispatches to specialized comparison functions based on Malli schema types:
    - Pattern objects: Direct regex comparison  
    - Malli schemas: Type-specific equality ([:re ...], [:enum ...], [:map ...])
    - Collections: Recursive element-wise comparison with depth tracking
    - Primitive values: Simple equality check
    
   Note: Functions are compared by name (see fns-equal?): identical
   predicates always match, same-named predicates from any namespace match,
   and different-named predicates (e.g. pos? vs neg?) do not. Anonymous
   functions have no name and are treated as equal. This is a heuristic --
   the comparator focuses on schema structure, not runtime behavior.
   
   Uses depth parameter for debugging indentation and infinite recursion prevention."
  ([m1 :- MObject
    m2 :- MObject]
   (malli-equal? m1 m2 0))
  ([m1 :- MObject
    m2 :- MObject
    depth :- s/Int]
   (let [print-debug (make-debug-printer depth)]
     (cond
        ;; Simple/Atomic comparisons
       (and (fn? m1) (fn? m2))
       (fns-equal? m1 m2 print-debug)

        ;; regex Pattern objects
       (and (instance? Pattern m1) (instance? Pattern m2))
       (regex-equal? m1 m2 print-debug)

        ;; Schema-specific comparisons
       (and (enum-schema? m1) (enum-schema? m2))
       (enum-schema-equal? m1 m2 print-debug)

        ;; [:re ...] vector schemas
       (and (regex-schema? m1) (regex-schema? m2))
       (regex-schema-equal? m1 m2 depth print-debug malli-equal?)

        ;; Complex/Recursive comparisons
       (and (map-schema? m1) (map-schema? m2))
       (map-schema-equal? m1 m2 depth print-debug malli-equal?)

        ;; raw maps (non-schema)
       (and (map? m1) (map? m2))
       (value-equal? m1 m2 print-debug)

        ;; raw collections (vectors, sets)
       (and (coll? m1) (coll? m2))
       (collection-values-equal? m1 m2 depth print-debug malli-equal?)

        ;; Fallback
       :else
       (value-equal? m1 m2 print-debug)))))

(s/defn malli-equiv? :- s/Bool
  "Compares two Malli schemas for compatibility/equivalence, allowing extra fields.
   
   More permissive than malli-equal?:
   - Maps: Allows extra keys in either schema
   - Enums: Allows extra values in either schema  
   - Other types: Falls back to strict equality"
  ([m1 :- MObject
    m2 :- MObject]
   (malli-equiv? m1 m2 0))
  ([m1 :- MObject
    m2 :- MObject
    depth :- s/Int]
   (let [print-debug (make-debug-printer depth)]
     (cond
       ;; Same logic as malli-equal?, but maps and enums use loose comparison
       ;; (allows extra keys/values in either schema).

       ;; Maps -- loose comparison (allows extra keys in either)
       (and (map-schema? m1) (map-schema? m2))
       (map-schema-equiv? m1 m2 depth print-debug malli-equiv?)

       ;; Enums -- loose comparison (allows extra values in either)
       (and (enum-schema? m1) (enum-schema? m2))
       (enum-schema-equiv? m1 m2 print-debug)

       ;; Everything else -- strict equality
       :else
       (malli-equal? m1 m2 depth)))))
