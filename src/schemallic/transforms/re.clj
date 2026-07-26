(ns ^:no-doc schemallic.transforms.re
  (:require
   [clojure.string :as str]
   [schema.core :as s]
   [schemallic.checks.malli :refer [string-base?]]))

(def re-escape-map
  "Map of regex metacharacters to their escaped forms.
   Dots are handled separately via [.] since test.chuck doesn't support \\."
  {\+ "[+]" \* "[*]" \? "[?]" \( "[(]" \) "[)]"
   \[ "[[]" \] "[]]" \{ "[{]" \} "[}]" \\ "[\\]" \| "[|]" \^ "[^]" \$ "[$]"})

(s/defn escape-re :- s/Str
  "Escape a string for use in a regex pattern.
   Uses character class [.] for dot since test.chuck doesn't support \\."
  [s :- s/Str]
  (-> s
      (str/escape re-escape-map)
      (str/replace #"\." "[.]")))

(s/defn string-constraint->re :- s/Any
  "Convert a string constraint prop to a Malli [:re] schema.
   Returns the base unchanged when no string constraint props are present.
   Used to provide generation via Malli's native :re schema."
  [base :- s/Any
   props :- {s/Keyword s/Any}]
  (cond
    (:re props)         [:re (:re props)]
    (and (:starts-with props) (string-base? base))
    [:re (re-pattern (str "^" (escape-re (:starts-with props)) ".*"))]
    (and (:ends-with props) (string-base? base))
    [:re (re-pattern (str ".*" (escape-re (:ends-with props)) "$"))]
    (and (:contains props) (string-base? base))
    [:re (re-pattern (str ".*" (escape-re (:contains props)) ".*"))]
    :else               base))
