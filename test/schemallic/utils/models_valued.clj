(ns schemallic.utils.models-valued)

(defn mk-def [name type value]
  `(schemallic.core/def ~name :- ~type ~value))