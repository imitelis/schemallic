(ns schemallic.comparator.core
  (:require
   [schema.core :as s]
   [schemallic.comparator.debug :refer [make-debug-printer]]
   [schemallic.comparator.loose :refer [enum-schema-equiv? map-schema-equiv?]]
   [schemallic.comparator.recursive :refer [collection-equal? map-schema-equal?
                                            regex-schema-equal? vector-equal?]]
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
       true

       (and (instance? Pattern m1) (instance? Pattern m2))
       (regex-equal? m1 m2 print-debug)

       ;; Schema-specific comparisons
       (and (enum-schema? m1) (enum-schema? m2))
       (enum-schema-equal? m1 m2 print-debug)

       (and (regex-schema? m1) (regex-schema? m2))
       (regex-schema-equal? m1 m2 depth print-debug malli-equal?)

       ;; Complex/Recursive comparisons
       (and (map-schema? m1) (map-schema? m2))
       (map-schema-equal? m1 m2 depth print-debug malli-equal?)

       (and (map? m1) (map? m2))
       (value-equal? m1 m2 print-debug)

       (and (vector? m1) (vector? m2))
       (vector-equal? m1 m2 depth print-debug malli-equal?)

       (and (coll? m1) (coll? m2))
       (collection-equal? m1 m2 depth print-debug malli-equal?)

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
       ;; Same logic as malli-equal?, but...

       ;; Maps - loose comparison
       (and (map-schema? m1) (map-schema? m2))
       (map-schema-equiv? m1 m2 depth print-debug malli-equiv?)

       ;; Enums - loose comparison  
       (and (enum-schema? m1) (enum-schema? m2))
       (enum-schema-equiv? m1 m2 print-debug)

       ;; Everything else - malli-equal?
       :else
       (malli-equal? m1 m2 depth)))))
