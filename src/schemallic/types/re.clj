(ns schemallic.types.re)

(def re-escape-map
  "Map of regex metacharacters to their escaped forms.
   Dots are handled separately via [.] since test.chuck doesn't support \\."
  {\+ "[+]" \* "[*]" \? "[?]" \( "[(]" \) "[)]"
   \[ "[[]" \] "[]]" \{ "[{]" \} "[}]" \\ "[\\]" \| "[|]" \^ "[^]" \$ "[$]"})
