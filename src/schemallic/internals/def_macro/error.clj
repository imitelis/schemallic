
(ns schemallic.internals.def-macro.error
  (:require
   [clojure.string :refer [join]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject MValErrors]]
   [schemallic.types.schema :refer [SObject]]))

(s/defn malli-schema-message :- s/Str
  "Convert Malli schema or raw schema vector to human-readable message"
  [s :- MObject]
  (cond
    ;; Malli Schema protocol object -- unwrap to its vector form and retry
    (satisfies? m/Schema s)
    (recur (m/form s))

    ;; standard Malli vector schemas
    (vector? s)
    (let [[tag & args] s]
      (case tag
        :vector (str "a vector of " (malli-schema-message (first args)))
        :set    (str "a set of " (malli-schema-message (first args)))
        :map-of (let [[k v] args]
                  (str "a map from " (malli-schema-message k)
                       " to " (malli-schema-message v)))
        :map    "a map with the required structure"
        :enum   (str "one of " (pr-str args))

        ;; fallback for unknown vectors
        (str s)))

    ;; Basic Malli types / keywords
    (= s :string)  "a string"
    (= s :int)     "an integer"
    (= s :float)   "a float"
    (= s :double)  "a double"
    (= s :boolean) "a boolean"
    (= s :keyword) "a keyword"
    (= s :symbol)  "a symbol"
    (= s :uuid)    "a UUID"
    (= s :inst)    "an instant"

    ;; fallback
    :else (str s)))

(s/defn format-validation-error :- s/Str
  "Format error message showing original Schema.core schema, not Malli"
  [var-name :- s/Str
   ori-sch  :- SObject
   key-val  :- s/Any
   expln     :- (s/maybe MValErrors)]
  (let [err-details (some->> expln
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
    (str "Schema validation failed for variable '" var-name "'.\n"
         "Expected: " (pr-str ori-sch) "\n"
         "Actual value: " (pr-str key-val) "\n"
         (when err-details
           (str "Validation errors:\n" err-details)))))
