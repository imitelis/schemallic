(ns schemallic.helpers.defn-form
  (:require
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.interop.malli :refer [unwrap-primitives]]
   [schemallic.validators.malli :refer [malli-schema?]]))

(defn normalize-arities-form
  "Detect if the function has single or multiple arities and normalize to a sequence of arities"
  [forms]
  (if (vector? (first forms))
    [forms]
    forms))

(defn schema->malli-form
  "Converts a schema type to a Malli schema if it isn’t already one."
  [schema-type]
  (if (malli-schema? schema-type)
    schema-type
    `(-> ~schema-type schema->malli unwrap-primitives)))

(defn arg-validation-form
  "Generates a runtime Malli validation form for a single function argument."
  [{:keys [name type]}]
  (let [malli-schema (schema->malli-form type)]
    `(when-not (m/validate ~malli-schema ~name)
       (throw (ex-info (str "Argument validation failed: " '~name " is not a valid " '~type)
                       {:argument '~name
                        :value ~name
                        :expected-type '~type
                        :malli-schema ~malli-schema
                        :explanation (m/explain ~malli-schema ~name)})))))

(defn return-validation-form
  "Generates a runtime Malli validation form for a function’s return value."
  [fn-name return-type body]
  (let [malli-schema (schema->malli-form return-type)]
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
