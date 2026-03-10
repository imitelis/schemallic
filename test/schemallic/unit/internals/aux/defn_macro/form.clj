(ns schemallic.unit.internals.aux.defn-macro.form)

(defn nodes [form]
  (tree-seq coll? seq form))

(defn contains-node? [form x]
  (some #{x} (nodes form)))