(ns schemallic.fixtures.aux.models-valued)

(defn mk-def [name type value]
  `(schemallic.core/def ~name :- ~type ~value))