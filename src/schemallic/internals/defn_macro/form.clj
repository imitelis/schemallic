(ns schemallic.internals.defn-macro.form
  (:require
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.transformers.malli :refer [primitives->malli]]
   [schemallic.validators.malli :refer [malli-schema?]]))

(defn normalize-arities-form
  "Normalize function arities, preserving docstring if present.
   
   Handles:
   - Single arity: (\"doc\" [args] body) or ([args] body)  
   - Multi arity: (\"doc\" ([args1] body1) ([args2] body2))
   - Mixed: (\"doc\" [args] body) - single arity with docstring"
  [forms]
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

(defn schema->malli-form
  "Converts a schema type to a Malli schema if it isn’t already one."
  [schema-type]
  ;; If the user already supplied a Malli schema, keep it as-is.
  ;; Otherwise, build a form that converts the schema type at runtime.
  (if (malli-schema? schema-type)
    schema-type
    ;; This is syntax-quoted so the conversion happens in generated code,
    ;; not at macro expansion time.
    `(-> ~schema-type
         schema->malli
         primitives->malli)))

(defn arg-validation-form
  "Generates a runtime Malli validation form for a single function argument."
  [{:keys [name type]}]
  ;; Precompute the Malli schema *form* once so it can be reused
  ;; in both validation and error reporting.
  (let [malli-schema (schema->malli-form type)]
    ;; Generate a runtime check that throws with rich context on failure.
    `(when-not (m/validate ~malli-schema ~name)
       (throw (ex-info
               (str "Argument validation failed: " '~name " is not a valid " '~type)
               {:argument '~name
                :value ~name
                :expected-type '~type
                :malli-schema ~malli-schema
                :explanation (m/explain ~malli-schema ~name)})))))

(defn return-validation-form
  "Generates a runtime Malli validation form for a function’s return value."
  [fn-name return-type body]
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