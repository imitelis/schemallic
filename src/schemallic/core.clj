;; Copyright (c) David Saavedra (imitelis). All rights reserved.
;; The use and distribution terms for this software are covered by the
;; Eclipse Public License 1.0 (https://opensource.org/license/epl-1-0/)
;; which can be found in the file LICENSE at the root of this distribution.
;; By using this software in any fashion, you are agreeing to be bound by
;; the terms of this license.
;; You must not remove this notice, or any other, from this software.

(ns schemallic.core
  (:refer-clojure :exclude [defn Inst])
  (:require
   [clojure.walk :as walk]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.helpers.defn-macro :refer [parse-args
                                          convert-to-malli]]
   [schemallic.helpers.defn-validation :refer [validate-output]]
   [schemallic.interop.malli :refer [unwrap-primitives]]))

;; Schema primitives
(def Int
  "Any integral number."
  s/Int)

(def Str
  "A string."
  s/Str)

(def Keyword
  "A keyword."
  s/Keyword)

(def Symbol
  "A symbol."
  s/Symbol)

(def Num
  "Any number."
  s/Num)

(def Bool
  "Boolean true or false."
  s/Bool)

(def Inst
  "A representation of #inst."
  s/Inst)

(def Uuid
  "A representation of #uuid."
  s/Uuid)

(def Any
  "Any value, including nil."
  s/Any)

;; Schema predicates
(def pred
  "Schema predicate validator."
  s/pred)

(def eq
  "A value that must be (= v)."
  s/eq)

(def maybe
  "A value that must either be nil or satisfy the schema."
  s/maybe)

(def enum
  "A value that must be = to some element of vs."
  s/enum)

(def cond-pre
  "A replacement for either that constructs a conditional schema based on the schema spec preconditions of 
   the component schemas.

   Given a datum, the preconditions for each schema (which typically check just the outermost class) are tested 
   against the datum in turn. The first schema whose precondition matches is greedily selected, and the datum 
   is validated against that schema. Unlike either, a validation failure is final (and there is no backtracking to 
   try other schemas that might match).

   Thus, cond-pre is only suitable for schemas with mutually exclusive preconditions (e.g., s/Int and s/Str). If 
   this doesn't hold (e.g. {:a s/Int} and {:b s/Str}), you must use conditional instead and provide an explicit 
   condition for distinguishing the cases."
  s/cond-pre)

(def constrained
  "A schema with an additional post-condition. Differs from conditional with a single schema, in that the 
   predicate checked after the main schema. This can lead to better error messages, and is often better suited 
   for coercion."
  s/constrained)

(def conditional
  "Define a conditional schema. Takes args like cond, (conditional pred1 schema1 pred2 schema2 ...), and checks 
   the first schemaX where predX (an ordinary Clojure function that returns true or false) returns true on the 
   value. Unlike cond, throws if the value does not match any condition. :else may be used as a final condition in 
   the place of (constantly true). More efficient than either, since only one schema must be checked. An optional 
   final argument can be passed, a symbol to appear in error messages when none of the conditions match."
  s/conditional)

(def optional-key
  "An optional key in a map."
  s/optional-key)

;; Macros helper
(def def-registry
  "Registry atom that stores converted Malli schemas by name.
   
   This allows schema definitions to reference each other by symbol name,
   enabling recursive and cross-referenced schema definitions. When a schema
   is defined using the `def` macro, its converted Malli form is stored here
   so other schemas can reference it during conversion."
  (atom {}))

;; Schemallic macros
(defmacro def
  "Define a named schema that converts from Schema.core to Malli format.
     
   This macro:
   1. Converts the input schema from Schema format to Malli format
   2. Resolves any symbol references to previously defined schemas in the registry
   3. Stores the converted result in the registry for future reference
   4. Defines a var with the converted Malli schema
     
   The registry is essential for handling recursive schemas and cross-references
   between schema definitions.
     
   Example:
     (def User {:id Int :name Str})
     (def Post {:author User :content Str})"
  [name schema]
  (let [lit `(quote ~schema)]
    `(let [s# ~schema
           ;; Walk schema and replace any symbols that exist in registry
           ;; with their already converted Malli version
           processed# (walk/postwalk
                       (fn [x#]
                         (if (and (symbol? x#)
                                  (contains? @schemallic.core/def-registry x#))
                           (get @schemallic.core/def-registry x#)
                           x#))
                       s#)
           m# (schema->malli processed#)
           final-result# (unwrap-primitives m#)]
       (swap! schemallic.core/def-registry assoc '~name final-result#)
       (def ~(with-meta name {:schemallic/schema lit})
         final-result#))))

(defmacro defn
  "Define a function with Schemallic type annotations using Malli validation.
   
   Converts schema.core syntax to Malli validation while preserving the familiar
   schema.core/defn interface. Provides both compile-time and run-time validation.
   
   Example:
    (defn my-pos-func :- Bool 
    [a :- Num]
    (>= a 0))"
  [fn-name & args]
  (let [has-return-type? (and (>= (count args) 2) (= :- (first args)))
        [return-type remaining-args] (if has-return-type?
                                       [(second args) (drop 2 args)]
                                       [nil args])
        [arg-vec & body] remaining-args
        arg-specs (parse-args arg-vec)
        arg-names (mapv :name arg-specs)]

    ;; Compile-time validation
    (validate-output fn-name body return-type arg-specs def-registry)

    ;; Helper function to detect if a symbol is a Malli schema
    (let [arg-validations (for [{:keys [name type]} arg-specs]
                            (let [malli-schema (convert-to-malli type)]
                              `(when-not (m/validate ~malli-schema ~name)
                                 (throw (ex-info (str "Argument validation failed: " '~name " is not a valid " '~type)
                                                 {:argument '~name
                                                  :value ~name
                                                  :expected-type '~type
                                                  :malli-schema ~malli-schema
                                                  :explanation (m/explain ~malli-schema ~name)})))))

          return-validation (when return-type
                              (let [malli-schema (convert-to-malli return-type)]
                                `(let [result# (do ~@body)]
                                   (if (m/validate ~malli-schema result#)
                                     result#
                                     (throw (ex-info (str "Return value validation failed: function " '~fn-name
                                                          " returned " (pr-str result#) " but expected " '~return-type)
                                                     {:function '~fn-name
                                                      :value result#
                                                      :expected-type '~return-type
                                                      :malli-schema ~malli-schema
                                                      :explanation (m/explain ~malli-schema result#)}))))))

          validated-body (if return-validation [return-validation] body)]

      `(clojure.core/defn ~fn-name ~arg-names
         ~@arg-validations
         ~@validated-body))))

(def validate
  "Returns true if value is valid according to given schema. Creates the validator for every call. When performance 
   matters, (re-)use validator instead."
  m/validate)

#_(defn explain
  "Returns explanation data for why value is not valid according to given schema."
  [schema value & opts]
  (apply m/explain schema value opts))