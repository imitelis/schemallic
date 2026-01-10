(ns schemallic.helpers.compile-validation
  (:require
   [clojure.string :as string]
   [malli.core :as m]
   [schemallic.helpers.schema-clopen :refer [maybe-clopen]]
   [schemallic.helpers.schema-registry :refer [store-schema]]
   [schemallic.converter.core :refer [schema->malli]]))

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

(defn validated-var-form?
  "Check if args represent a validated variable form: (def name :- schema value)"
  [args]
  (and (= 4 (count args))
       (= ':- (second args))))

(defn schema-def-form?
  "Check if args represent a schema definition form: (def name schema)"
  [args]
  (= 2 (count args)))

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

(defn malli-schema-to-message
  "Convert Malli schema to human-readable message"
  [schema]
  (cond
    ;; Handle Malli schema objects
    (satisfies? m/Schema schema)
    (let [form (m/form schema)]
      (cond
        ;; map
        (and (vector? form) (= (first form) :map))
        "a map with the required structure"

        ;; vector
        (and (vector? form) (= (first form) :vector))
        (let [[_ item-schema] form]
          (str "a vector of "
               (malli-schema-to-message item-schema)))

        ;; set
        (and (vector? form) (= (first form) :set))
        (let [[_ item-schema] form]
          (str "a set of "
               (malli-schema-to-message item-schema)))

        ;; map-of
        (and (vector? form) (= (first form) :map-of))
        (let [[_ key-schema val-schema] form]
          (str "a map from "
               (malli-schema-to-message key-schema)
               " to "
               (malli-schema-to-message val-schema)))

        ;; fallback to schema type
        :else
        (malli-schema-to-message (m/type schema))))

    ;; Basic Malli types
    (= schema :string) "a string"
    (= schema :int) "an integer"
    (= schema :float) "a float"
    (= schema :double) "a double"
    (= schema :boolean) "a boolean"
    (= schema :keyword) "a keyword"
    (= schema :symbol) "a symbol"
    (= schema :uuid) "a UUID"
    (= schema :inst) "an instant"

    ;; Fallback
    :else
    (str schema)))

(defn format-validation-error
  "Format error message showing original Schema.core schema, not Malli"
  [var-name original-schema value explanation]
  (let [error-details (when explanation
                        (->> (:errors explanation)
                             (map (fn [{:keys [path value schema]}]
                                    (str "  - " (if (seq path)
                                                  (str "Value at path " (pr-str path) " ")
                                                  "Value ")
                                         "should be " (malli-schema-to-message schema)
                                         ", got: " (pr-str value))))
                             (string/join "\n")))]
    (str "Schema validation failed for variable '" var-name "'.\n"
         "Expected: " (pr-str original-schema) "\n"
         "Actual value: " (pr-str value) "\n"
         (when error-details
           (str "Validation errors:\n" error-details)))))

(defn validated-var-expansion
  "Generate expansion for validated variable case: (def name :- schema value)"
  [name schema value]
  `(let [schema# ~schema
         value# ~value
         malli-schema# (schema->malli schema#)]
     ;; Validate the value against the schema
     (when-not (m/validate malli-schema# value#)
       (let [explanation# (m/explain malli-schema# value#)
             error-msg# (format-validation-error '~name schema# value# explanation#)]
         (throw (ex-info error-msg#
                         {:variable-name '~name
                          :expected-schema schema#
                          :actual-value value#
                          :validation-explanation explanation#
                          :error-type :schema-validation-failed}))))

     ;; Create the validated def
     (def ~(with-meta name {:schemallic/validated-var true
                            :schemallic/schema `(quote ~schema)})
       ~value)))

(defn schema-def-expansion
  "Generate expansion for schema definition case: (def name schema)"
  [name schema]
  (let [lit `(quote ~schema)]
    `(let [schema-val# ~schema
           schema-meta# (meta schema-val#)
           raw-schema# (store-schema '~name schema-val#)
           result# (maybe-clopen '~name raw-schema#)
           final-result# (cond-> result#
                           schema-meta# (with-meta schema-meta#))]

       ;; Attach the schemallic/schema meta to track the original Schema.core form
       (def ~(with-meta name {:schemallic/schema lit}) final-result#)

       ;; Merge any original value metadata into the Var itself
       (when schema-meta#
         (alter-meta! #'~name merge schema-meta#))

       ;; Return the Var
       final-result#)))