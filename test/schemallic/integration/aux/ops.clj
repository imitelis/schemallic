(ns schemallic.integration.aux.ops)

(defn entry-key [e]
  (if (sequential? e) (first e) e))
