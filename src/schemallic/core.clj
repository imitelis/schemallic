;; Copyright (c) David Saavedra (imitelis). All rights reserved.
;; The use and distribution terms for this software are covered by the
;; Eclipse Public License 1.0 (https://opensource.org/license/epl-1-0/)
;; which can be found in the file LICENSE at the root of this distribution.
;; By using this software in any fashion, you are agreeing to be bound by
;; the terms of this license.
;; You must not remove this notice, or any other, from this software.

(ns schemallic.core
  (:refer-clojure :exclude [defn Inst type])
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.generator.core :refer [random-edn random-schema]]
   [schemallic.helpers.compile-validation :refer [detect-arities
                                                  validate-output]]
   [schemallic.helpers.runtime-validation :refer [arg-validation-form
                                                  parse-args parse-return-type
                                                  return-validation-form]]
   [schemallic.helpers.schema-clopen :refer [maybe-clopen]]
   [schemallic.helpers.schema-meta :refer [attach-meta]]
   [schemallic.helpers.schema-registry :refer [store-schema]]))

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
  "An optional key in a map"
  s/optional-key)

;; Schemallic macros
(defmacro def
  "Define a named schema by converting a Schema.core schema to Malli format.

   This macro does several things:
   1. Converts the provided Schema.core schema to a Malli-compatible schema
      (via `store-schema`), resolving references to other schemas.
   2. Applies optional 'closed' map logic via metadata:
      - ^:closed → applies `apply-clopen-flag` to make the map closed.
      - ^:open   → explicitly open map (optional; open is default).
      - No metadata → open map by default.
   3. Attaches metadata from the original schema to the final Malli schema value.
   4. Attaches metadata to the Var itself, allowing `(meta User)` to retrieve schema info.
   5. Defines the Var with `:schemallic/schema` meta for tracking the original schema.

   Example usage:
     (def User {:id Int :name Str})
     (def Post {:author User :content Str})

   Notes:
   - Works for nested schemas and recursive references.
   - Metadata is preserved both on the value and the Var.
   - Open/closed map behavior is determined solely by metadata.

   Parameters:
   - name   : symbol to define the Var.
   - schema : map representing the schema (Schema.core style)."
  [name schema]
  (let [lit `(quote ~schema)]
    `(let [schema-val# ~schema
           schema-meta# (meta schema-val#)
           raw-schema# (store-schema '~name schema-val#)
           result# (maybe-clopen '~name raw-schema#)]

       ;; Attach the schemallic/schema meta to track the original Schema.core form
       (def ~(with-meta name {:schemallic/schema lit}) result#)

       ;; Attach metadata from the original schema to the Var
       (attach-meta #'~name schema-val# result#)

       ;; Merge any original value metadata into the Var itself
       (when schema-meta#
         (alter-meta! #'~name merge schema-meta#))

       ;; Return the Var
       #'~name)))

(defmacro defn
  "Define a function with Schemallic type annotations using Malli validation.

   - Preserves the familiar schema.core/defn interface.
   - Converts schema.core type hints to Malli schemas.
   - Performs both compile-time and run-time validation.

   Example:
     (defn my-pos-func :- Bool
       [a :- Num]
       (>= a 0))"
  [fn-name & args]
  ;; ... rest of implementation
  (let [[return-type forms] (parse-return-type args)
        arities (detect-arities forms)]

    ;; Process each arity directly in the macro
    `(clojure.core/defn ~fn-name
       ~@(for [[arg-vec & body] arities]
           (let [arg-specs (parse-args arg-vec)
                 arg-names (mapv :name arg-specs)]

             ;; Compile-time validation happens here
             (validate-output fn-name body return-type arg-specs)

             ;; Build body with run-time argument validation
             (let [validated-body (concat
                                   (map arg-validation-form arg-specs)
                                   (if return-type
                                     [(return-validation-form fn-name return-type body)]
                                     body))]
               `(~arg-names ~@validated-body)))))))

;; Schemallic generators
(clojure.core/defn gen-schema
  "Generates a random schema map with a specified number of keys and depth.
   Each key can be optionally wrapped with s/optional-key, and values are
   recursively generated using random-schema and random-value constructors.
   
   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth"
  ([]
   (gen-schema 5 3))
  ([num-keys]
   (gen-schema num-keys 3))
  ([num-keys depth]
   (random-schema num-keys depth)))

(clojure.core/defn gen-edn
  "Generate a random EDN map with keyword keys and depth-safe nested values.
   
   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth"
  ([]
   (gen-edn 5 3))
  ([num-keys]
   (gen-edn num-keys 3))
  ([num-keys depth]
   (random-edn num-keys depth)))

;; Malli wrappers
(clojure.core/defn form
  "Returns a Malli-style validation result for a schema.core schema and value."
  [schema]
  (let [malli (schema->malli schema)]
    (m/form malli)))

(clojure.core/defn type
  "Returns a Malli-style schema type for a schema.core schema."
  [schema]
  (let [malli (schema->malli schema)]
    (m/type malli)))

(clojure.core/defn validate
  "Validates a value against a given schema. Returns true if the value conforms, false otherwise."
  [schema value]
  (let [malli (schema->malli schema)]
    (m/validate malli value)))

(clojure.core/defn explain
  "Checks a value against a given schema and returns nil if valid, or a detailed explanation map if invalid."
  [schema value]
  (let [malli (schema->malli schema)]
    (m/explain malli value)))