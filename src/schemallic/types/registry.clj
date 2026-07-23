(ns schemallic.types.registry
  (:require
   [malli.core :as m]
   [malli.registry :as mr]))

;; WARNING: @@#'malli.registry/registry* double-dereferences a private var
;; to capture the atom backing malli's default registry. This couples us
;; to malli's internal implementation — will break if malli changes how
;; registry* is stored or accessed. The `set-default-registry!` call
;; also has load-time side effects, making load order important.

(mr/set-default-registry!
 (mr/composite-registry
  (mr/fast-registry {:inst (@#'malli.core/-simple-schema {:type :inst :pred inst?})})
  @@#'malli.registry/registry*))
