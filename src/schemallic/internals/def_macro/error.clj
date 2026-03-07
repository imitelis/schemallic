
(ns schemallic.internals.def-macro.error
  (:require
   [clojure.string :refer [join]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliFormatErrors MalliObject]]
   [schemallic.types.schema :refer [SchemaObject]]))

(s/defn malli-schema-message :- s/Str
  "Convert Malli schema or raw schema vector to human-readable message"
  [sch :- MalliObject]
  (cond
    ;; Malli schema object -> get its form and recurse
    (satisfies? m/Schema sch)
    (recur (m/form sch))

    ;; Vector schemas
    (vector? sch)
    (let [[tag & args] sch]
      (case tag
        :vector (str "a vector of " (malli-schema-message (first args)))
        :set    (str "a set of " (malli-schema-message (first args)))
        :map-of (let [[k v] args]
                  (str "a map from " (malli-schema-message k)
                       " to " (malli-schema-message v)))
        :map    "a map with the required structure"
        :enum   (str "one of " (pr-str args))

        ;; fallback for unknown vectors
        (str sch)))

    ;; Basic Malli types / keywords
    (= sch :string)  "a string"
    (= sch :int)     "an integer"
    (= sch :float)   "a float"
    (= sch :double)  "a double"
    (= sch :boolean) "a boolean"
    (= sch :keyword) "a keyword"
    (= sch :symbol)  "a symbol"
    (= sch :uuid)    "a UUID"
    (= sch :inst)    "an instant"

    ;; fallback
    :else (str sch)))

(s/defn format-validation-error :- s/Str
  "Format error message showing original Schema.core schema, not Malli"
  [vname :- s/Str
   osch  :- SchemaObject
   sval  :- s/Any
   expl  :- (s/maybe MalliFormatErrors)]
  (let [error-details (some->> expl
                               :errors
                               seq
                               (map (fn [{:keys [path value schema]}]
                                      (str "  - "
                                           (if (seq path)
                                             (str "Value at path " (pr-str path) " ")
                                             "Value ")
                                           "should be " (malli-schema-message schema)
                                           ", got: " (pr-str value))))
                               (join "\n"))]
    (str "Schema validation failed for variable '" vname "'.\n"
         "Expected: " (pr-str osch) "\n"
         "Actual value: " (pr-str sval) "\n"
         (when error-details
           (str "Validation errors:\n" error-details)))))