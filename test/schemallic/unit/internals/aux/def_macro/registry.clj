(ns schemallic.unit.internals.aux.def-macro.registry
  (:require [schemallic.internals.def-macro.registry :as registry]))

(defn reset-registry []
  (registry/reset-default-registry))

(defn with-ns
  "Run f with *ns* bound to a throwaway namespace, so registry keys are
   qualified as if defined from that namespace."
  [ns-name f]
  (binding [*ns* (create-ns ns-name)]
    (f)))
