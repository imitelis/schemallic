(ns schemallic.internals.defn-macro.form
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.checks.malli :refer [malli-symbol?]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.transforms.malli :refer [primitives->malli]]
   [schemallic.types.schema :refer [SLiteralMap STypedArg]])
  (:import
   [clojure.lang ISeq]))

(s/defn normalize-arities-form :- [[SLiteralMap]]
  "Normalize function arities, preserving docstring if present.

   Handles:
   - Single arity: (\"doc\" [args] body) or ([args] body)
   - Multi arity: (\"doc\" ([args1] body1) ([args2] body2))
   - Mixed: (\"doc\" [args] body) - single arity with docstring"
  [forms :- [SLiteralMap]]
  (cond
    ;; Empty forms
    (empty? forms)
    []

    ;; Single arity without docstring
    (and (= 1 (count forms))
         (vector? (first forms)))
    [forms]  ; Wrap in list to normalize

    ;; Single arity with docstring
    (and (>= (count forms) 2)
         (string? (first forms))
         (vector? (second forms)))
    [(rest forms)]  ; Remove docstring, wrap args+body

    ;; Multi-arity with docstring
    (and (>= (count forms) 2)
         (string? (first forms))
         (every? list? (rest forms)))
    (rest forms)  ; Remove docstring, return arity lists

    ;; Multi-arity without docstring
    (every? list? forms)
    forms

    ;; Default case
    :else
    [forms]))

(s/defn schema->malli-form :- (s/cond-pre s/Symbol s/Keyword ISeq)
  "Converts a schema type to a Malli schema if it isn't already one."
  [schema-type :- SLiteralMap]
  ;; If the user already supplied a Malli schema, keep it as-is.
  ;; Otherwise, build a form that converts the schema type at runtime.
  (if (malli-symbol? schema-type)
    schema-type
    ;; This is syntax-quoted so the conversion happens in generated code,
    ;; not at macro expansion time.
    `(-> ~schema-type
         schema->malli
         primitives->malli)))

(s/defn arg-validation-form :- ISeq
  "Generates a runtime Malli validation form for a single function argument."
  [spec :- STypedArg]
  ;; Precompute the Malli schema *form* once so it can be reused
  ;; in both validation and error reporting.
  (let [{:keys [sym schema]} spec
        malli-schema (schema->malli-form schema)]
    ;; Generate a runtime check that throws with rich context on failure.
    `(when-not (m/validate ~malli-schema ~sym)
       (throw (ex-info
               (str "Argument validation failed: " '~sym " is not a valid " '~schema)
               {:argument '~sym
                :value ~sym
                :expected-type '~schema
                :malli-schema ~malli-schema
                :explanation (m/explain ~malli-schema ~sym)})))))

(s/defn return-validation-form :- ISeq
  "Generates a runtime Malli validation form for a function’s return value."
  [fn-name :- s/Symbol
   return-type :- SLiteralMap
   body :- [SLiteralMap]]
  ;; Convert the declared return type into a Malli schema form once.
  (let [malli-schema (schema->malli-form return-type)]
    ;; Wrap the function body so we can validate the produced value.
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
