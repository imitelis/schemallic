
(ns ^:no-doc schemallic.internals.def-macro.error
  "Validation error formatting for the def macro.

   Renders value-validation failures as readable messages, converting the
   Malli explanation into plain-language wording."
  (:require
   [clojure.string :refer [join]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.props.error :refer [error-message]]
   [schemallic.props.malli :refer [collection-types numeric-types]]
   [schemallic.transforms.malli :refer [malli-type->name]]
   [schemallic.types.malli :refer [MObject MValErrors]]
   [schemallic.types.schema :refer [SObject]]))

(s/defn native-constraint-message :- (s/maybe s/Str)
  "Render a custom message for native :min/:max constraints that Malli
   validates on the base node itself (e.g. [:int {:min 18}]).
   These bypass wrap-props' [:fn] machinery, so without this users would see
   the raw schema form instead of a friendly message. Mirrors the wording of
   the equivalent custom props (:min-length, :min-count, :gt)."
  [tag :- (s/maybe s/Keyword)
   opts :- (s/maybe {s/Keyword s/Any})]
  (let [bound-msg (fn [bound word]
                    (when-let [v (get opts bound)]
                      (cond
                        (numeric-types tag)    (str "must be " word " " v)
                        (= tag :string)        (str "must have " word " " v " characters")
                        (collection-types tag) (str "must have " word " " v " elements")
                        :else                  (str "must be " word " " v))))
        min-msg (bound-msg :min "at least")
        max-msg (bound-msg :max "at most")]
    (when (or min-msg max-msg)
      (join ", " (remove nil? [min-msg max-msg])))))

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
    (let [[tag & args] s
          opts (when (map? (first args)) (first args))
          native-msg (native-constraint-message tag opts)
          args (if opts (next args) args)]
      (or native-msg
          (case tag
            :fn (let [pred (first args)
                      msg  (or (:schemallic/message opts)
                               (when-let [prop-key (:schemallic/prop opts)]
                                 (when-let [msg-fn (get error-message prop-key)]
                                   (msg-fn (:schemallic/val opts))))
                               (cond
                                 (= pred pos?)     "a positive number"
                                 (= pred neg?)     "a negative number"
                                 (= pred even?)    "an even number"
                                 (= pred odd?)     "an odd number"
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
            :re     (or (:schemallic/message opts)
                        (str "match " (pr-str (first args))))
            :and    (str "must satisfy all of: "
                         (join ", " (map malli-schema-message args)))

            ;; fallback for unknown vectors
            (str s))))

    ;; Basic Malli types / keywords
    (keyword? s)
    (or (malli-type->name s) (str s))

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
