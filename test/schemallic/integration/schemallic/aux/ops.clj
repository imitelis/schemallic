(ns schemallic.integration.schemallic.aux.ops)

(defn entry-key [e]
  (if (sequential? e) (first e) e))
