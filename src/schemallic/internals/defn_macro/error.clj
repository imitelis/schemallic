(ns schemallic.internals.defn-macro.error)

(defn compile-validation-error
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
