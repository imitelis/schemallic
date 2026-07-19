(ns schemallic.types.registry
  (:require
   [malli.core :as m]
   [malli.registry :as mr]))

(mr/set-default-registry!
 (mr/composite-registry
  (mr/fast-registry {:inst (@#'malli.core/-simple-schema {:type :inst :pred inst?})})
  @@#'malli.registry/registry*))
