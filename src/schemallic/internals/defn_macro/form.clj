(ns ^:no-doc schemallic.internals.defn-macro.form
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.converter.protocol :as p]
   [schemallic.error :refer [raise]]
   [schemallic.transforms.schema :refer [binding->schema-key sym->keyword]]
   [schemallic.types.registry :as registry]
   [schemallic.types.schema :refer [SLiteralMap STypedArg]])
  (:import
   [clojure.lang ISeq]))

(s/defn nested-destructuring-for-key :- (s/maybe s/Any)
  "Given a destructuring form and a keyword schema key, find the nested
   destructuring form for that key. Handles :keys, :strs, :syms, and explicit bindings.
   For explicit bindings like {nested-form :address}, returns nested-form."
  [ds-form :- s/Any
   schema-key :- s/Keyword]
  (when (map? ds-form)
    (let [;; Check if schema-key matches a :keys binding
          keys-match (when-let [ks (:keys ds-form)]
                       (first (filter #(= (keyword %) schema-key) ks)))
          ;; Check :strs
          strs-match (when-let [ss (:strs ds-form)]
                       (first (filter #(= (keyword (name %)) schema-key) ss)))
          ;; Check :syms
          syms-match (when-let [ss (:syms ds-form)]
                       (first (filter #(= (keyword (name %)) schema-key) ss)))
          ;; Check explicit bindings: {binding-name quoted-key} or {nested-form :key-name}
          ;; Returns the binding NAME (left side) which could be a map (nested destructuring)
          explicit-match (some (fn [[bk sv]]
                                 (when (and (not (keyword? bk))
                                            (= (sym->keyword sv) schema-key))
                                   bk))
                               (dissoc ds-form :keys :strs :syms :or :as :when :while))
          binding-name (or keys-match strs-match syms-match explicit-match)]
      (when binding-name
        (if (map? binding-name)
          ;; The binding name IS the nested destructuring form (e.g., {[x y] :coords})
          binding-name
          ;; Otherwise, look up the nested form from the ds-form
          (get ds-form binding-name))))))

(s/defn or-keys-from-destructuring :- (s/maybe #{s/Any})
  "Extracts schema keys that should be optional based on :or defaults.
   Returns a set of schema keys that have defaults (should be optional in validation)."
  [destructuring-form :- s/Any]
  (when (map? destructuring-form)
    (when-let [or-map (:or destructuring-form)]
      (let [binding-map (binding->schema-key destructuring-form)]
        (set (map (fn [binding-name]
                    (or (binding-map (name binding-name))
                        (binding-map binding-name)
                        (sym->keyword binding-name)))
                  (keys or-map)))))))

(s/defn apply-optional-recursive :- SLiteralMap
  "Recursively walk destructuring form and schema together, adding
   {:optional true} for :or-defaulted keys at each level."
  [ds-form :- s/Any
   schema :- SLiteralMap]
  (cond
    ;; Both are maps with keyword keys — walk entries
    (and (map? schema) (map? ds-form) (every? keyword? (keys schema)))
    (let [or-keys (or-keys-from-destructuring ds-form)
          convert-entry
          (fn [[k v]]
            (cond
              ;; Nested map schema — recurse
              (and (keyword? k) (map? v) (map? ds-form))
              (let [nested-ds (nested-destructuring-for-key ds-form k)]
                (if nested-ds
                  [k (apply-optional-recursive nested-ds v)]
                  [k `(schemallic.converter.protocol/convert ~v)]))
              ;; Top-level key with :or default
              (and (keyword? k) or-keys (or-keys k))
              [k {:optional true} `(schemallic.converter.protocol/convert ~v)]
              ;; Regular key
              :else
              [k `(schemallic.converter.protocol/convert ~v)]))]
      (into [:map] (map convert-entry schema)))
    ;; Not a map — pass through
    :else
    schema))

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
   If schema is a Malli vector form (starts with :map, :vector, etc.), returns it unchanged.
   Otherwise wraps in schemallic.converter.protocol/convert since it handles both
   Schema.core objects and Malli forms correctly."
  [schema-type :- SLiteralMap]
  (if (and (vector? schema-type)
           (keyword? (first schema-type)))
    ;; Already a Malli form (possibly with embedded convert calls)
    schema-type
    `(schemallic.converter.protocol/convert ~schema-type)))

(s/defn arg-validation-form :- ISeq
  "Generates a runtime Malli validation form for a single function argument.
   For destructured args (has :destructuring), validates the temp-sym (raw value).
   For simple args (has :sym), validates the sym directly.
   For rest args (:rest true), converts sequence to map/vector before validation.
   Skips validation for rest args when no values provided (nil).
   For destructured args with :or defaults, marks those keys as optional in validation.
   Returns nil if no schema annotation is present."
  [spec :- STypedArg]
  (when-let [schema (:schema spec)]
    (let [sym (or (:temp-sym spec) (:sym spec))
          effective-schema (if (:destructuring spec)
                             (apply-optional-recursive (:destructuring spec) schema)
                             schema)
          malli-schema (schema->malli-form effective-schema)]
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
             (when-not (m/validate ~malli-schema ~validate-sym {:registry registry/default-registry})
               (raise :defn-macro/argument-validation
                      (str "Argument validation failed: " '~sym " is not a valid " '~effective-schema)
                      {:argument '~sym
                       :value ~validate-sym
                       :expected-type '~effective-schema
                       :malli-schema ~malli-schema
                       :explanation (m/explain ~malli-schema ~validate-sym {:registry registry/default-registry})}))))
        ;; Regular args: validate directly
        `(when-not (m/validate ~malli-schema ~sym {:registry registry/default-registry})
           (raise :defn-macro/argument-validation
                  (str "Argument validation failed: " '~sym " is not a valid " '~effective-schema)
                  {:argument '~sym
                   :value ~sym
                   :expected-type '~effective-schema
                   :malli-schema ~malli-schema
                   :explanation (m/explain ~malli-schema ~sym {:registry registry/default-registry})}))))))

(s/defn return-validation-form :- ISeq
  "Generates a runtime Malli validation form for a function's return value."
  [fn-name :- s/Symbol
   return-type :- SLiteralMap
   body :- [SLiteralMap]]
  ;; Convert the declared return type into a Malli schema form once.
  (let [malli-schema (schema->malli-form return-type)]
    ;; Wrap the function body so we can validate the produced value.
    `(let [result# (do ~@body)]
       (if (m/validate ~malli-schema result# {:registry registry/default-registry})
         result#
         (raise :defn-macro/return-validation
                (str "Return value validation failed: function " '~fn-name
                     " returned " (pr-str result#) " but expected " '~return-type)
                {:function '~fn-name
                 :value result#
                 :expected-type '~return-type
                 :malli-schema ~malli-schema
                 :explanation (m/explain ~malli-schema result# {:registry registry/default-registry})})))))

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
