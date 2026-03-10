(ns schemallic.unit.internals.aux.def-macro.clopen)

(defn make-var [sym value & [metadata]]
  (intern *ns* sym (if metadata (with-meta value metadata) value)))
