(ns schemallic.internals.defn-macro.form
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.protocol :as p]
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
  "Converts a schema type to a Malli schema if it isn't already one.
   Always wraps in schemallic.protocol/convert since it handles both
   Schema.core objects and Malli forms correctly (Malli forms pass through unchanged)."
  [schema-type :- SLiteralMap]
  `(schemallic.protocol/convert ~schema-type))

(s/defn arg-validation-form :- ISeq
  "Generates a runtime Malli validation form for a single function argument.
   For destructured args (has :destructuring), validates the temp-sym (raw value).
   For simple args (has :sym), validates the sym directly.
   For rest args (:rest true), converts sequence to map/vector before validation.
   Skips validation for rest args when no values provided (nil).
   Returns nil if no schema annotation is present."
  [spec :- STypedArg]
  (when-let [schema (:schema spec)]
    (let [sym (or (:temp-sym spec) (:sym spec))
          malli-schema (schema->malli-form schema)]
      (if (:rest spec)
        ;; Rest args: raw value is a sequence - validate only when non-nil
        (let [validate-sym (cond
                             ;; Map destructuring: convert seq to map
                             (and (:destructuring spec) (map? (:destructuring spec)))
                             `(apply hash-map ~sym)

                             ;; Vector destructuring or plain & sym: convert seq to vector
                             :else
                             `(vec ~sym))]
          `(when ~sym
             (when-not (m/validate ~malli-schema ~validate-sym)
               (throw (ex-info
                       (str "Argument validation failed: " '~sym " is not a valid " '~schema)
                       {:argument '~sym
                        :value ~validate-sym
                        :expected-type '~schema
                        :malli-schema ~malli-schema
                        :explanation (m/explain ~malli-schema ~validate-sym)})))))
        ;; Regular args: validate directly
        `(when-not (m/validate ~malli-schema ~sym)
           (throw (ex-info
                   (str "Argument validation failed: " '~sym " is not a valid " '~schema)
                   {:argument '~sym
                    :value ~sym
                    :expected-type '~schema
                    :malli-schema ~malli-schema
                    :explanation (m/explain ~malli-schema ~sym)})))))))

(s/defn return-validation-form :- ISeq
  "Generates a runtime Malli validation form for a function's return value."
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

(s/defn destructure-let-form :- ISeq
  "Wraps body forms in a let that destructures temp-syms into their binding forms.
   For each spec with :destructuring, generates [destructured-form temp-sym] bindings.
   Returns body unchanged if no destructured args are present."
  [specs  :- [STypedArg]
   body   :- ISeq]
  (let [ds-specs (filter :destructuring specs)]
    (if (seq ds-specs)
      (let [bindings (vec (mapcat (fn [s] [(:destructuring s) (:temp-sym s)]) ds-specs))]
        `((let [~@bindings] ~@body)))
      body)))
