(ns ^:no-doc schemallic.internals.defn-macro.check
  "Defn-macro compile-time checks.

   Validates return types at macro time: literal primitives, registered
   collections, and mismatches against parameter schemas."
  (:require
   [schema.core :as s]
   [schemallic.checks.malli :refer [comparable-form? malli-subtype?
                                    value-matches-collection-kind?]]
   [schemallic.converter.core]
   [schemallic.converter.protocol :as p]
   [schemallic.internals.def-macro.protocol :refer [default-registry
                                                    get-schema
                                                    SchemallicRegistry]]
   [schemallic.internals.defn-macro.error :refer [compile-validation-error]]
   [schemallic.types.malli :refer [MCollKinds]]
   [schemallic.types.schema :refer [SArgMeta SLiteralMap SObject]])
  (:import
   [clojure.lang Var]))

(s/defn check-primitive-type :- (s/eq nil)
  "Validate primitive types at compile time. Returns nil or throws."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)]
  (case return-type
    s/Bool (when-not (boolean? last-expr)
             (compile-validation-error fn-name last-expr return-type {}))
    s/Str (when-not (string? last-expr)
            (compile-validation-error fn-name last-expr return-type {}))
    s/Int (when-not (integer? last-expr)
            (compile-validation-error fn-name last-expr return-type {}))
    s/Num (when-not (number? last-expr)
            (compile-validation-error fn-name last-expr return-type {}))
    s/Keyword (when-not (keyword? last-expr)
                (compile-validation-error fn-name last-expr return-type {}))
    s/Symbol (when-not (symbol? last-expr)
               (compile-validation-error fn-name last-expr return-type {}))
    s/Uuid (when-not (uuid? last-expr)
             (compile-validation-error fn-name last-expr return-type {}))
    s/Inst (when-not (inst? last-expr)
             (compile-validation-error fn-name last-expr return-type {}))
    s/Any nil
    nil))

(s/defn check-collection-structure :- (s/eq nil)
  "Validate a registered collection shape, defaulting to map-like schemas."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)
   schema-kind :- s/Any]
  (when-not (value-matches-collection-kind? schema-kind last-expr)
    (compile-validation-error fn-name last-expr return-type
                              (if (contains? MCollKinds schema-kind)
                                {:structure (name schema-kind)}
                                {}))))

(s/defn check-enum-value :- (s/eq nil)
  "Validate a literal against a registered enum schema."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)
   schema-val  :- s/Any]
  (let [allowed-values (rest schema-val)]
    (when-not (some #(= % last-expr) allowed-values)
      (compile-validation-error fn-name last-expr return-type {:allowed-values allowed-values}))))

(s/defn check-collection-type :- (s/eq nil)
  "Validate collection schema types at compile time. Returns nil or throws."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)
   reg         :- SchemallicRegistry]
  (when (and (symbol? return-type) (some? (get-schema reg return-type)))
    (let [schema-val (get-schema reg return-type)
          schema-kind (when (vector? schema-val) (first schema-val))]
      (case schema-kind
        :enum (check-enum-value fn-name last-expr return-type schema-val)
        (check-collection-structure fn-name last-expr return-type schema-kind)))))

(s/defn resolve-symbol-var :- (s/maybe Var)
  "Resolve a schema symbol to its var. Falls back to schema.core for symbols
   namespaced as `s` when the ambient namespace has no such alias (e.g. unit
   tests running with *ns* not bound to the defining namespace)."
  [sym :- s/Symbol]
  (or (resolve sym)
      (when (= "s" (namespace sym))
        (resolve (symbol "schema.core" (name sym))))))

(s/defn resolve-schema-form :- (s/maybe s/Any)
  "Canonicalize a schema form to a comparable Malli form for compile-time
   equality checks. Symbols resolve through the registry first, then by
   dereferencing their var (handles schema.core aliases like m/PrimInt which
   resolve to the primitive schema they alias). Non-symbol schema objects are
   converted directly. Returns nil when the form cannot be canonicalized
   (unresolvable symbol or conversion error)."
  [schema-form :- (s/cond-pre s/Symbol SObject)
   reg :- SchemallicRegistry]
  (try
    (cond
      (symbol? schema-form)
      (or (get-schema reg schema-form)
          (when-let [resolved (resolve-symbol-var schema-form)]
            (when (var? resolved)
              (p/convert @resolved))))

      :else
      (p/convert schema-form))
    (catch Exception _ nil)))

(s/defn check-mismatch-type :- (s/eq nil)
  "Check for parameter type mismatches against the declared return type.
   Both sides are canonicalized (registry / var resolution / conversion)
   before comparison so aliases like m/PrimInt unify with the s/* primitive
   they alias. The check is skipped when either side cannot be canonicalized
   or embeds runtime functions, avoiding false positives. Returns nil or throws."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)
   arg-specs   :- [SArgMeta]]
  (when (symbol? last-expr)
    (when-let [match (first (filter #(= (or (:sym %) (:name %)) last-expr) arg-specs))]
      (let [param-type     (or (:type match) (:schema match))
            return-resolved (resolve-schema-form return-type @default-registry)
            param-resolved  (resolve-schema-form param-type @default-registry)]
        (when (and return-resolved param-resolved
                   (comparable-form? return-resolved)
                   (comparable-form? param-resolved))
          (when-not (malli-subtype? param-resolved return-resolved)
            (compile-validation-error fn-name last-expr return-type {:parameter-type param-type})))))))

(s/defn check-return-type :- (s/eq nil)
  "Perform compile-time validation of return type using a plain map registry.
   Returns nil or throws."
  [fn-name     :- s/Symbol
   body        :- [SLiteralMap]
   return-type :- (s/maybe (s/cond-pre s/Symbol SObject))
   arg-specs   :- [SArgMeta]]
  (when return-type
    (let [last-expr (last body)]
      (cond
        ;; Check literal values
        (and (not (list? last-expr)) (not (symbol? last-expr)))
        (do
          (check-primitive-type fn-name last-expr return-type)
          (check-collection-type fn-name last-expr return-type @default-registry))

        ;; Parameter mismatches
        (symbol? last-expr)
        (check-mismatch-type fn-name last-expr return-type arg-specs)))))
