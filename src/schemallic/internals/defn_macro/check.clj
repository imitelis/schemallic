(ns schemallic.internals.defn-macro.check
  (:require
   [schemallic.internals.defn-macro.error :refer [compile-validation-error]]))

(def ^:private inner-registry (atom {}))

(defn check-primitive-type
  "Validate primitive types at compile time"
  [fn-name last-expr return-type]
  (case return-type
    s/Bool (when-not (boolean? last-expr)
             (compile-validation-error fn-name last-expr return-type))
    s/Str (when-not (string? last-expr)
            (compile-validation-error fn-name last-expr return-type))
    s/Int (when-not (integer? last-expr)
            (compile-validation-error fn-name last-expr return-type))
    s/Num (when-not (number? last-expr)
            (compile-validation-error fn-name last-expr return-type))
    s/Keyword (when-not (keyword? last-expr)
                (compile-validation-error fn-name last-expr return-type))
    s/Symbol (when-not (symbol? last-expr)
               (compile-validation-error fn-name last-expr return-type))
    s/Uuid (when-not (uuid? last-expr)
             (compile-validation-error fn-name last-expr return-type))
    s/Inst (when-not (inst? last-expr)
             (compile-validation-error fn-name last-expr return-type))
    s/Any nil
    nil))

(defn check-collection-type
  "Validate collection schema types at compile time"
  [fn-name last-expr return-type registry]
  (when (and (symbol? return-type) (contains? @registry return-type))
    (let [schema-val (get @registry return-type)]
      (cond
        ;; Map schema
        (and (vector? schema-val) (= (first schema-val) :map))
        (when-not (map? last-expr)
          (compile-validation-error fn-name last-expr return-type :structure "map"))

        ;; Vector schema
        (and (vector? schema-val) (= (first schema-val) :vector))
        (when-not (vector? last-expr)
          (compile-validation-error fn-name last-expr return-type :structure "vector"))

        ;; Set schema
        (and (vector? schema-val) (= (first schema-val) :set))
        (when-not (set? last-expr)
          (compile-validation-error fn-name last-expr return-type :structure "set"))

        ;; Enum schema
        (and (vector? schema-val) (= (first schema-val) :enum))
        (let [allowed-values (rest schema-val)]
          (when-not (some #(= % last-expr) allowed-values)
            (compile-validation-error fn-name last-expr return-type :allowed-values allowed-values)))

        ;; Assume map-like
        :else
        (when-not (map? last-expr)
          (compile-validation-error fn-name last-expr return-type))))))

(defn check-mismatch-type
  "Check for parameter type mismatches"
  [fn-name last-expr return-type arg-specs]
  (when (symbol? last-expr)
    (when-let [param-type (->> arg-specs
                               (filter #(= (:name %) last-expr))
                               first
                               :type)]
      (when-not (= param-type return-type)
        (compile-validation-error fn-name last-expr return-type :parameter-type param-type)))))

(defn check-return-type
  "Perform compile-time validation of return type using a plain map registry"
  [fn-name body return-type arg-specs]
  (when return-type
    (let [last-expr (last body)]
      (cond
        ;; Check literal values
        (and (not (list? last-expr)) (not (symbol? last-expr)))
        (do
          (check-primitive-type fn-name last-expr return-type)
          (check-collection-type fn-name last-expr return-type inner-registry))

        ;; Parameter mismatches
        (symbol? last-expr)
        (check-mismatch-type fn-name last-expr return-type arg-specs)))))
