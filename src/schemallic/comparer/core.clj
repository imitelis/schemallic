(ns schemallic.comparer.core
  (:require
   [schema.core :as s]
   [schemallic.comparer.debug :refer [make-debug-printer]]
   [schemallic.comparer.loose :refer [enum-schema-equiv? map-schema-equiv?]]
   [schemallic.comparer.recursive :refer [collection-equal? map-schema-equal?
                                          regex-schema-equal? vector-equal?]]
   [schemallic.comparer.schema :refer [enum-schema? map-schema? regex-schema?]]
   [schemallic.comparer.simple :refer [enum-schema-equal? regex-equal?
                                       value-equal?]]
   [schemallic.types.malli :refer [MalliObject]])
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
  ([a :- MalliObject
    b :- MalliObject]
   (malli-equal? a b 0))
  ([a :- MalliObject
    b :- MalliObject
    depth :- s/Int]
   (let [print-debug (make-debug-printer depth)]
     (cond
       ;; Patterns
       (and (instance? Pattern a) (instance? Pattern b))
       (regex-equal? a b print-debug)

       ;; Functions
       (and (fn? a) (fn? b))
       true

       ;; Regex
       (and (regex-schema? a) (regex-schema? b))
       (regex-schema-equal? a b depth malli-equal?)

       ;; Enums
       (and (enum-schema? a) (enum-schema? b))
       (enum-schema-equal? a b print-debug)

       ;; Maps
       (and (map-schema? a) (map-schema? b))
       (map-schema-equal? a b depth print-debug malli-equal?)

       ;; Vectors
       (and (vector? a) (vector? b))
       (vector-equal? a b depth print-debug malli-equal?)

       ;; Collections
       (and (coll? a) (coll? b))
       (collection-equal? a b depth print-debug malli-equal?)

       ;; Fallback
       :else
       (value-equal? a b print-debug)))))

(s/defn malli-equiv? :- s/Bool
  "Compares two Malli schemas for compatibility/equivalence, allowing extra fields.
   
   More permissive than malli-equal?:
   - Maps: Allows extra keys in either schema
   - Enums: Allows extra values in either schema  
   - Other types: Falls back to strict equality"
  ([a :- MalliObject
    b :- MalliObject] 
   (malli-equiv? a b 0))
  ([a :- MalliObject
    b :- MalliObject
    depth :- s/Int]
   (let [print-debug (make-debug-printer depth)]
     (cond
       ;; Same logic as malli-equal?, but...

       ;; Maps - loose comparison
       (and (map-schema? a) (map-schema? b))
       (map-schema-equiv? a b depth print-debug malli-equiv?)

       ;; Enums - loose comparison  
       (and (enum-schema? a) (enum-schema? b))
       (enum-schema-equiv? a b print-debug)

       ;; Everything else - malli-equal?
       :else
       (malli-equal? a b depth)))))