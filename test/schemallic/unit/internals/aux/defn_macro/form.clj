(ns schemallic.unit.internals.aux.defn-macro.form
  (:require
   [clojure.test :refer [is]]))

(defn nodes [form]
  (tree-seq coll? seq form))

(defn contains-node? [form x]
  (some #{x} (nodes form)))

(defn assert-keys-in-form [form ks]
  (doseq [k ks]
    (is (contains-node? form k))))
