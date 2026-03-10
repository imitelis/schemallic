(ns schemallic.fixtures.aux.models-valued)

(defn mk-def [sym schema value]
  `(schemallic.core/def ~sym :- ~schema ~value))
