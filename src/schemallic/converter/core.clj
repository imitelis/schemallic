(ns schemallic.converter.core
  (:require
   [schema.core :as s]
   [schemallic.helpers.converter :refer [handle-eq 
                                         handle-enum 
                                         handle-maybe
                                         handle-conditional
                                         handle-fn 
                                         handle-re 
                                         handle-map 
                                         handle-map-of 
                                         handle-set
                                         handle-vector]]
   [schemallic.helpers.schema :refer [valid-vector-element?]]
   [schemallic.interop.malli :refer [literal->malli]]
   [schemallic.interop.schema :refer [schema->type]]
   [schemallic.types.malli :refer [MalliObj]]
   [schemallic.types.schema :refer [SchemaObj]])
  (:import
   [java.util.regex Pattern]
   [schema.core
    ConditionalSchema
    EnumSchema
    EqSchema
    Maybe]))

(s/defn s->m :- MalliObj
  [s :- SchemaObj]
  (or
   ;; === Primitive types ===
   ;; clojure.spec type
   (schema->type s)
   (cond
     ;; === Single types ===
     ;; schema.core s/eq
     (instance? EqSchema s)
     (handle-eq s)
     
     ;; schema.core s/enum
     (instance? EnumSchema s)
     (handle-enum s)

     ;; schema.core s/maybe
     (instance? Maybe s)
     (handle-maybe s->m s)

     ;; schema.core s/conditional
     (instance? ConditionalSchema s)
     (handle-conditional s->m s)

     ;; Function predicates
     (fn? s)
     (handle-fn s)

     ;; Regex patterns
     (instance? Pattern s)
     (handle-re s)

     ;; === Composite types ===
     ;; Single-element set -> treat as general set type
     (and (set? s) (= 1 (count s)))
     (handle-set s->m s)

     ;; Vector literal of specs -> tuple or vector
     (and (vector? s) (every? valid-vector-element? s))
     (handle-vector s->m s)

      ;; Map with schema keys -> map-of
     (and (map? s) (= 1 (count s)) (not (keyword? (ffirst s))))
     (handle-map-of s->m s)

     ;; Map -> recursively convert values (inner values are atoms or schemas)
     (map? s)
     (handle-map s->m s)

     ;; Literal value -> convert
     :else (literal->malli s))))