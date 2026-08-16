(ns ^:no-doc schemallic.transforms.regex
  "String constraint props to Malli [:re] schemas.

   Converts :re/:pattern/:starts-with/:ends-with/:contains (on string bases)
   into a [:re] schema carrying a friendly error message, so callers don't
   need a redundant [:fn] wrapper for the same constraint."
  (:require
   [clojure.string :as str]
   [schema.core :as s]
   [schemallic.checks.malli :refer [string-base?]]
   [schemallic.props.error :refer [error-message]]))

(def ^:private re-escape-map
  "Map of regex metacharacters to their escaped forms.
   Dots are handled separately via [.] since test.chuck doesn't support \\.
   `[` and `^` can't be expressed as character classes ([[[] is invalid and
   [^^] is a negated class matching everything but ^), so they use backslash
   escapes; `\\` uses [\\\\] inside a class."
  {\+ "[+]" \* "[*]" \? "[?]" \( "[(]" \) "[)]"
   \[ "\\[" \] "[]]" \{ "[{]" \} "[}]" \\ "[\\\\]" \| "[|]" \^ "\\^" \$ "[$]"})

(s/defn escape-re :- s/Str
  "Escape a string for use in a regex pattern.
   Uses character class [.] for dot since test.chuck doesn't support \\."
  [s :- s/Str]
  (-> s
      (str/escape re-escape-map)
      (str/replace #"\." "[.]")))

(s/defn string-constraint->re :- s/Any
  "Convert string constraint props to a Malli [:re] schema.
   Returns [base consumed] where consumed is the set of props converted to
   [:re], and base is either the [:re] schema or the base unchanged when no
   string constraint props apply.
   The [:re] schema carries the prop's friendly error message so callers don't
   need a redundant [:fn] wrapper to validate or describe the same constraint."
  [base :- s/Any
   props :- {s/Keyword s/Any}]
  (letfn [(re-with-msg [prop-key pattern]
            (let [msg (when-let [msg-fn (get error-message prop-key)]
                        (msg-fn (get props prop-key)))]
              [[:re {:error/fn (fn [_ _] (or msg "must match the pattern"))
                     :schemallic/message msg}
                pattern]
               #{prop-key}]))]
    (cond
      (:re props)         [[:re (:re props)] #{}]
      (and (:pattern props) (string-base? base))
      (re-with-msg :pattern (re-pattern (:pattern props)))
      (and (:starts-with props) (string-base? base))
      (re-with-msg :starts-with (re-pattern (str "^" (escape-re (:starts-with props)) ".*")))
      (and (:ends-with props) (string-base? base))
      (re-with-msg :ends-with (re-pattern (str ".*" (escape-re (:ends-with props)) "$")))
      (and (:contains props) (string-base? base))
      (re-with-msg :contains (re-pattern (str ".*" (escape-re (:contains props)) ".*")))
      :else [base #{}])))
