(ns schemallic.internals.def-macro.error
  (:require
   [clojure.string :refer [join]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaObject]]))

(s/defn malli-schema-message :- s/Str
  "Convert Malli schema or raw schema vector to human-readable message"
  [schema :- MalliObject]
  (cond
    ;; Malli schema object -> get its form and recurse
    (satisfies? m/Schema schema)
    (recur (m/form schema))

    ;; Vector schemas
    (vector? schema)
    (let [[tag & args] schema]
      (case tag
        :vector (str "a vector of " (malli-schema-message (first args)))
        :set    (str "a set of " (malli-schema-message (first args)))
        :map-of (let [[k v] args]
                  (str "a map from " (malli-schema-message k)
                       " to " (malli-schema-message v)))
        :map    "a map with the required structure"
        :enum   (str "one of " (pr-str args))

        ;; fallback for unknown vectors
        (str schema)))

    ;; Basic Malli types / keywords
    (= schema :string)  "a string"
    (= schema :int)     "an integer"
    (= schema :float)   "a float"
    (= schema :double)  "a double"
    (= schema :boolean) "a boolean"
    (= schema :keyword) "a keyword"
    (= schema :symbol)  "a symbol"
    (= schema :uuid)    "a UUID"
    (= schema :inst)    "an instant"

    ;; fallback
    :else (str schema)))

(s/defn format-validation-error :- s/Str
  "Format error message showing original Schema.core schema, not Malli"
  [var-name :- s/Str
   original-schema :- SchemaObject
   value :- s/Any
   explanation :- (s/maybe {:errors [{:path [(s/cond-pre s/Keyword s/Int s/Str)]
                                      :value MalliPrimitiveKeywords
                                      :schema MalliObject}]})]
  (let [errors (when explanation (:errors explanation))
        error-details (when (and errors (seq errors))
                        (->> errors
                             (map (fn [{:keys [path value schema]}]
                                    (str "  - " (if (seq path)
                                                  (str "Value at path " (pr-str path) " ")
                                                  "Value ")
                                         "should be " (malli-schema-message schema)
                                         ", got: " (pr-str value))))
                             (join "\n")))]

    (str "Schema validation failed for variable '" var-name "'.\n"
         "Expected: " (pr-str original-schema) "\n"
         "Actual value: " (pr-str value) "\n"
         (when error-details
           (str "Validation errors:\n" error-details)))))