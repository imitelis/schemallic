(ns schemallic.converter.core
  (:require
   [schema.core :as s]
   [schemallic.helpers.malli :refer [combine-branches]]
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

(s/defn schema->malli* :- MalliObj
  [schema :- SchemaObj]
  (or
   ;; === Primitive types ===
   ;; clojure.spec type
   (schema->type schema)
   (cond
     ;; === Single types ===
     ;; schema.core s/enum
     (instance? EnumSchema schema)
     (into [:enum] (:vs schema))

     ;; schema.core s/eq
     (instance? EqSchema schema)
     (if (fn? (:v schema)) [:fn (:v schema)] [:= (:v schema)])

     ;; schema.core s/maybe
     (instance? Maybe schema)
     [:maybe (schema->malli* (.-schema ^Maybe schema))]

     ;; schema.core s/conditional
     (instance? ConditionalSchema schema)
     (combine-branches (map (comp schema->malli* second) (:preds-and-schemas schema)))

     ;; Function predicates
     (fn? schema)
     [:fn schema]

     ;; Regex patterns
     (instance? Pattern schema)
     [:re schema]

     ;; === Composite types ===
     ;; Single-element set -> treat as general set type
     (and (set? schema) (= 1 (count schema)))
     (let [elem (first schema)]
       [:set (schema->malli* elem)])

     ;; Vector literal of specs -> tuple or vector
     (and (vector? schema)
          (every? #(or (keyword? %)
                       (vector? %)
                       (map? %)
                       (instance? Pattern %)
                       (= % s/Str)
                       (= % s/Int)
                       (= % s/Num)
                       (= % s/Bool)
                       (= % s/Uuid)
                       (= % s/Keyword)) schema))
     (if (= 1 (count schema))
       [:vector (schema->malli* (first schema))]   ;; single element → vector
       (into [:tuple] (map schema->malli* schema))) ;; multiple elements → tuple

      ;; Map with schema keys -> map-of
     (and (map? schema)
          (= 1 (count schema))
          (let [[k _] (first schema)]
            (not (keyword? k))))
     (let [[k v] (first schema)]
       [:map-of (schema->malli* k) (schema->malli* v)])

     ;; Map -> recursively convert values (inner values are atoms or schemas)
     (map? schema)
     (into
      [:map]
      (map (fn [[k v]]
             [k (schema->malli* v)])
           schema))

     ;; Literal value -> convert
     :else (literal->malli schema))))