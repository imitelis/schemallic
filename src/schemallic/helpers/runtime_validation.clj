(ns schemallic.helpers.runtime-validation
  (:require
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.interop.malli :refer [unwrap-primitives]]
   [schemallic.predicates.malli :refer [malli-schema?]]))

(defn parse-args
  "Parse typed arguments from vector like [x :- s/Int y :- s/Str]"
  [arg-vec]
  (loop [remaining arg-vec
         specs []]
    (if (< (count remaining) 3)
      specs
      (let [[name arrow type & rest] remaining]
        (if (= arrow :-)
          (recur rest (conj specs {:name name :type type}))
          (recur (drop 1 remaining) specs))))))

(defn parse-return-type
  "Detects and extracts the optional return type from a Schemallic-style arg list."
  [args]
  (if (and (>= (count args) 2) (= :- (first args)))
    [(second args) (drop 2 args)]
    [nil args]))

(defn convert-to-malli
  "Converts a schema type to a Malli schema if it isn’t already one."
  [schema-type]
  (if (malli-schema? schema-type)
    schema-type
    `(-> ~schema-type schema->malli unwrap-primitives)))

(defn arg-validation-form
  "Generates a runtime Malli validation form for a single function argument."
  [{:keys [name type]}]
  (let [malli-schema (convert-to-malli type)]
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
  (let [malli-schema (convert-to-malli return-type)]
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
