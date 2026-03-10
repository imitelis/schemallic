(ns schemallic.unit.internals.aux.def-macro.clopen)

(defn make-var [sym value & [meta]]
  (intern *ns* sym (if meta (with-meta value meta) value)))