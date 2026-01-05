(ns schemallic.helpers.compile-validation)

(def ^:private inner-registry (atom {}))

(defn compile-error
  "Create a compile-time validation error"
  [fn-name last-expr return-type & {:keys [structure allowed-values parameter-type]}]
  (let [base-msg (str "Compile-time validation failed: function " fn-name
                      " returns " (pr-str last-expr) " but expects " return-type)
        msg (cond
              structure (str base-msg " (" structure ")")
              allowed-values (str base-msg " (one of " allowed-values ")")
              parameter-type (str base-msg " (parameter type " parameter-type ")")
              :else base-msg)
        data {:function fn-name
              :return-value last-expr
              :expected-type return-type}
        full-data (cond-> data
                    structure (assoc :expected-structure structure)
                    allowed-values (assoc :allowed-values allowed-values)
                    parameter-type (assoc :parameter-type parameter-type))]
    (throw (ex-info msg full-data))))

(defn check-primitive
  "Validate primitive types at compile time"
  [fn-name last-expr return-type]
  (case return-type
    s/Bool (when-not (boolean? last-expr)
             (compile-error fn-name last-expr return-type))
    s/Str (when-not (string? last-expr)
            (compile-error fn-name last-expr return-type))
    s/Int (when-not (integer? last-expr)
            (compile-error fn-name last-expr return-type))
    s/Num (when-not (number? last-expr)
            (compile-error fn-name last-expr return-type))
    s/Keyword (when-not (keyword? last-expr)
                (compile-error fn-name last-expr return-type))
    s/Symbol (when-not (symbol? last-expr)
               (compile-error fn-name last-expr return-type))
    s/Uuid (when-not (uuid? last-expr)
             (compile-error fn-name last-expr return-type))
    s/Inst (when-not (inst? last-expr)
             (compile-error fn-name last-expr return-type))
    s/Any nil
    nil))

(defn check-custom
  "Validate custom schema types at compile time"
  [fn-name last-expr return-type registry]
  (when (and (symbol? return-type) (contains? @registry return-type))
    (let [schema-val (get @registry return-type)]
      (cond
        ;; Map schema
        (and (vector? schema-val) (= (first schema-val) :map))
        (when-not (map? last-expr)
          (compile-error fn-name last-expr return-type :structure "map"))

        ;; Vector schema
        (and (vector? schema-val) (= (first schema-val) :vector))
        (when-not (vector? last-expr)
          (compile-error fn-name last-expr return-type :structure "vector"))

        ;; Set schema
        (and (vector? schema-val) (= (first schema-val) :set))
        (when-not (set? last-expr)
          (compile-error fn-name last-expr return-type :structure "set"))

        ;; Enum schema
        (and (vector? schema-val) (= (first schema-val) :enum))
        (let [allowed-values (rest schema-val)]
          (when-not (some #(= % last-expr) allowed-values)
            (compile-error fn-name last-expr return-type :allowed-values allowed-values)))

        ;; Assume map-like
        :else
        (when-not (map? last-expr)
          (compile-error fn-name last-expr return-type))))))

(defn check-mismatch
  "Check for parameter type mismatches"
  [fn-name last-expr return-type arg-specs]
  (when (symbol? last-expr)
    (when-let [param-type (->> arg-specs
                               (filter #(= (:name %) last-expr))
                               first
                               :type)]
      (when-not (= param-type return-type)
        (compile-error fn-name last-expr return-type :parameter-type param-type)))))

(defn detect-arities
  "Detect if the function has single or multiple arities and normalize to a sequence of arities"
  [forms]
  (if (vector? (first forms))
    [forms]
    forms))

(defn validate-output
  "Perform compile-time validation of return type using a plain map registry"
  [fn-name body return-type arg-specs]
  (when return-type
    (let [last-expr (last body)]
      (cond
        ;; Check literal values
        (and (not (list? last-expr)) (not (symbol? last-expr)))
        (do
          (check-primitive fn-name last-expr return-type)
          (check-custom fn-name last-expr return-type inner-registry))

        ;; Parameter mismatches
        (symbol? last-expr)
        (check-mismatch fn-name last-expr return-type arg-specs)))))