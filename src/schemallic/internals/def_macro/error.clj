
(ns ^:no-doc schemallic.internals.def-macro.error
  "Validation error formatting for the def macro.

   Renders value-validation failures as readable messages, converting the
   Malli explanation into plain-language wording."
  (:require
   [clojure.string :refer [join]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.props.error :refer [error-message]]
   [schemallic.types.malli :refer [MObject MValErrors]]
   [schemallic.types.schema :refer [SObject]]))

(s/defn malli-schema-message :- s/Str
  "Convert Malli schema or raw schema vector to human-readable message.
   Handles [:fn] schemas with :schemallic/prop metadata from wrap-props."
  [s :- MObject]
  (cond
    ;; Malli Schema protocol object -- unwrap to its vector form and retry
    (satisfies? m/Schema s)
    (recur (m/form s))

    ;; standard Malli vector schemas
    (vector? s)
    (let [[tag & args] s]
      (case tag
        :fn (let [opts (when (map? (first args)) (first args))
                  pred (if opts (second args) (first args))
                  msg  (or (:schemallic/message opts)
                           (when-let [prop-key (:schemallic/prop opts)]
                             (when-let [msg-fn (get error-message prop-key)]
                               (msg-fn (:schemallic/val opts))))
                           (cond
                             (= pred pos?)   "a positive number"
                             (= pred neg?)   "a negative number"
                             (= pred even?)  "an even number"
                             (= pred odd?)   "an odd number"
                             (= pred integer?) "an integer"
                             (= pred string?)  "a string"
                             (= pred map?)     "a map"
                             :else (str "satisfies " (pr-str pred))))]
              msg)
        :vector (str "a vector of " (malli-schema-message (first args)))
        :set    (str "a set of " (malli-schema-message (first args)))
        :map-of (let [[k v] args]
                  (str "a map from " (malli-schema-message k)
                       " to " (malli-schema-message v)))
        :map    "a map with the required structure"
        :enum   (str "one of " (pr-str args))
        :re     (let [opts (when (map? (first args)) (first args))
                      pattern (if opts (second args) (first args))]
                  (or (:schemallic/message opts)
                      (str "match " (pr-str pattern))))
        :and    (str "must satisfy all of: "
                     (join ", " (map malli-schema-message args)))

        ;; fallback for unknown vectors
        (str s)))

    ;; Basic Malli types / keywords
    (= s :string)  "a string"
    (= s :int)     "an integer"
    (= s :number)  "a number"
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
  "Format error message showing original Schema.core schema, not Malli.
   Uses malli-schema-message which handles [:fn] with prop metadata."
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

(s/defn format-conditional-error :- s/Str
  "Format error for cond-pre/conditional with branch info.
   Shows which branch was attempted and whether it failed on predicate or schema."
  [errors :- [{:branch-index s/Int
               :predicate-desc s/Str
               :schema-desc s/Str
               :failed-on s/Keyword}]]
  (let [branch-errors (group-by :branch-index errors)]
    (str "conditional branches tried:\n"
         (join "\n"
               (map (fn [[idx errs]]
                      (let [err (first errs)
                            pred-desc (:predicate-desc err)
                            schema-desc (:schema-desc err)
                            failed-on (:failed-on err)]
                        (str "  " (inc idx) ". " pred-desc
                             (if (= failed-on :predicate)
                               " — predicate failed"
                               (str " — " schema-desc " failed")))))
                    (sort-by key branch-errors))))))
