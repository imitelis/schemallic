(ns schemallic.unit.internals.aux.def-macro.registry
  (:require [schemallic.internals.def-macro.registry :as registry]))

(defn reset-registry []
  (registry/reset-default-registry))
