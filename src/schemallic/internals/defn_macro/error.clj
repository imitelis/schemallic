(ns ^:no-doc schemallic.internals.defn-macro.error
  "Defn-macro compile-time error reporting.

   Builds the ex-info raised when compile-time return-type validation
   fails, decorating the message with the optional details."
  (:require
   [schema.core :as s]
   [schemallic.error.core :refer [raise]]
   [schemallic.types.schema :refer [CompValErrOpts SLiteralMap SObject]]))

(s/defn compile-validation-error :- s/Any
  "Create a compile-time validation error (always throws `ex-info`).

   Pass `opt-flds` as `{}` when no optional details apply."
  [fn-name     :- s/Symbol
   last-expr   :- SLiteralMap
   return-type :- (s/cond-pre s/Symbol SObject)
   opt-flds    :- CompValErrOpts]
  (let [{:keys [structure allowed-values parameter-type]} opt-flds
        base-msg (str "Compile-time validation failed: function " fn-name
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
    (raise :defn-macro/compile-validation msg full-data)))
