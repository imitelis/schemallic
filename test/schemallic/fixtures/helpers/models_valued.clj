(ns schemallic.fixtures.helpers.models-valued)

(defn mk-def [sym schema value]
  `(schemallic.core/def ~sym :- ~schema ~value))

(defn mk-def-doc
  [sym doc schema value]
  `(schemallic.core/def ~sym ~doc :- ~schema ~value))

(defn mk-def-meta
  [sym metadata schema value]
  `(schemallic.core/def ~(with-meta sym metadata) :- ~schema ~value))

(defn mk-def-doc-meta
  [sym metadata doc schema value]
  `(schemallic.core/def ~(with-meta sym metadata) ~doc :- ~schema ~value))
