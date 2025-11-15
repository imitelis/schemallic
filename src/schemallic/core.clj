;; Copyright (c) David Saavedra (imitelis). All rights reserved.
;; The use and distribution terms for this software are covered by the
;; Eclipse Public License 1.0 (https://opensource.org/license/epl-1-0/)
;; which can be found in the file LICENSE at the root of this distribution.
;; By using this software in any fashion, you are agreeing to be bound by
;; the terms of this license.
;; You must not remove this notice, or any other, from this software.

(ns schemallic.core
  (:require
   [schema.core :as s]
   ;; [schemallic.converters :refer [convert-key-with-meta]]
   [schemallic.interop :refer [literal->malli schema-type]]
   [schemallic.types :refer [vector-malli-types]]
   [schemallic.utiln :refer [combine-branches]])
  (:import
   [java.util.regex Pattern]
   [schema.core
    ConditionalSchema
    EnumSchema
    EqSchema
    Maybe]))

(defn schema->malli* [schema]
  (or
   ;; === Primitive types ===
   ;; clojure.spec type
   (schema-type schema)
   (cond
     ;; === Single types ===
     ;; schema.core s/enum
     (instance? EnumSchema schema)
     (into [:enum] (:vs schema))

     ;; schema.core s/eq
     (instance? EqSchema schema)
     (let [v (:v schema)]
       (if (fn? v)
         [:fn v]
         [:= v]))

     ;; schema.core s/maybe
     (instance? Maybe schema)
     [:maybe (schema->malli* (.-schema ^Maybe schema))]

     ;; schema.core s/conditional
     (instance? ConditionalSchema schema)
     (let [preds-and-schemas (:preds-and-schemas schema)
           branches (for [[_ s] preds-and-schemas]
                      (schema->malli* s))]
       (combine-branches branches))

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

(defn schema->malli [schema]
  (let [malli (schema->malli* schema)]
    ;; Wrap top-level bare types in vector
    (if (or (keyword? malli)
            (symbol? malli)
            (vector-malli-types malli))
      [malli]
      malli)))

(def ExampleConditional
  (s/conditional
   fn? fn?
   nil? (s/eq nil)))

(schema->malli ExampleConditional)
(schema->malli {:example ExampleConditional})

(s/conditional string? s/Str)
[[string? s/Str]]

;; (s/validate User {:id 1 :name "Alice" :email ""})
;; (schema->malli User)
(schema->malli {:age s/Str})

