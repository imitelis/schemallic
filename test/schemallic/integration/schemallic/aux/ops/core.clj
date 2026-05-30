(ns schemallic.integration.schemallic.aux.ops.core)

(defn entry-key [e]
  (if (sequential? e) (first e) e))
