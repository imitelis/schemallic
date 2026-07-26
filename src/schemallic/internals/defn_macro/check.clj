(ns ^:no-doc schemallic.internals.defn-macro.check
  (:require
   [schema.core :as s]
   [schemallic.internals.def-macro.registry :as registry]
   [schemallic.internals.defn-macro.error :refer [compile-validation-error]]
   [schemallic.types.schema :refer [SArgMeta SLiteralMap SObject]]))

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

(s/defn check-collection-type :- (s/eq nil)
  "Validate collection schema types at compile time. Returns nil or throws."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)
   reg         :- registry/SchemallicRegistry]
  (when (and (symbol? return-type) (some? (registry/get-schema reg return-type)))
    (let [schema-val (registry/get-schema reg return-type)]
      (cond
        ;; Map schema
        (and (vector? schema-val) (= (first schema-val) :map))
        (when-not (map? last-expr)
          (compile-validation-error fn-name last-expr return-type {:structure "map"}))

        ;; Vector schema
        (and (vector? schema-val) (= (first schema-val) :vector))
        (when-not (vector? last-expr)
          (compile-validation-error fn-name last-expr return-type {:structure "vector"}))

        ;; Set schema
        (and (vector? schema-val) (= (first schema-val) :set))
        (when-not (set? last-expr)
          (compile-validation-error fn-name last-expr return-type {:structure "set"}))

        ;; Enum schema
        (and (vector? schema-val) (= (first schema-val) :enum))
        (let [allowed-values (rest schema-val)]
          (when-not (some #(= % last-expr) allowed-values)
            (compile-validation-error fn-name last-expr return-type {:allowed-values allowed-values})))

        ;; Assume map-like
        :else
        (when-not (map? last-expr)
          (compile-validation-error fn-name last-expr return-type {}))))))

(s/defn check-mismatch-type :- (s/eq nil)
  "Check for parameter type mismatches. Returns nil or throws."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)
   arg-specs   :- [SArgMeta]]
  (when (symbol? last-expr)
    (when-let [match (first (filter #(= (or (:sym %) (:name %)) last-expr) arg-specs))]
      (let [param-type (or (:type match) (:schema match))]
        (when-not (= param-type return-type)
          (compile-validation-error fn-name last-expr return-type {:parameter-type param-type}))))))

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
          (check-collection-type fn-name last-expr return-type registry/default-registry))

        ;; Parameter mismatches
        (symbol? last-expr)
        (check-mismatch-type fn-name last-expr return-type arg-specs)))))
