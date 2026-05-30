(ns schemallic.fixtures.aux.models-operated)

(defn entry-key [e]
  (if (sequential? e) (first e) e))
