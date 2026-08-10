(ns schemallic.unit.internals.aux.def-macro.registry
  (:require [schemallic.internals.def-macro.protocol :as protocol]))

(defn reset-registry []
  (protocol/reset-default-registry))

(defn with-ns
  "Run f with *ns* bound to a throwaway namespace, so registry keys are
   qualified as if defined from that namespace."
  [ns-sym f]
  (binding [*ns* (create-ns ns-sym)]
    (f)))
