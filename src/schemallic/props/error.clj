(ns ^:no-doc schemallic.props.error
  "Human-readable messages for prop violations.

   Maps each prop key to a message template (a fn of the prop value) used by
   [:fn] wrappers and schema explain output.")

(def error-message
  "Maps prop keys to human-readable message templates.
   Used by wrap-props (stores in [:fn] opts) and malli-schema-message (generates messages).
   Function values accept an optional prop value argument for dynamic messages."
  {:gt          (fn [v] (str "must be greater than " v))
   :lt          (fn [v] (str "must be less than " v))
   :multiple-of (fn [v] (str "must be a multiple of " v))
   :positive    (fn [_] "must be positive")
   :negative    (fn [_] "must be negative")
   :even        (fn [_] "must be even")
   :odd         (fn [_] "must be odd")
   :max-digits  (fn [v] (str "must have at most " v " digits"))
   :decimal-places (fn [v] (str "must have at most " v " decimal places"))
   :min-length  (fn [v] (str "must have at least " v " characters"))
   :max-length  (fn [v] (str "must have at most " v " characters"))
   :re          (fn [_] "must match the pattern")
   :pattern     (fn [v] (str "must match the pattern " v))
   :starts-with (fn [v] (str "must start with \"" v "\""))
   :ends-with   (fn [v] (str "must end with \"" v "\""))
   :contains    (fn [v] (str "must contain \"" v "\""))
   :lower-case  (fn [_] "must be lowercase")
   :upper-case  (fn [_] "must be uppercase")
   :non-blank   (fn [_] "must not be blank")
   :min-count   (fn [v] (str "must have at least " v " elements"))
   :max-count   (fn [v] (str "must have at most " v " elements"))
   :non-empty   (fn [_] "must not be empty")
   :empty       (fn [_] "must be empty")
   :distinct    (fn [_] "must have distinct elements")
   :sorted      (fn [_] "must be sorted")
   :sorted-desc (fn [_] "must be sorted in descending order")
   :pred        (fn [v] (str "must satisfy " (pr-str v)))})
