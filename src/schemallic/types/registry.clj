(ns schemallic.types.registry
  (:require
   [malli.core :as m]
   [malli.registry :as mr]))

"Adds :inst as a Malli type, merged with the current dynamic registry.
@@#' = double-deref: var -> atom -> snapshot (frozen at load time).
Order matters: fast-registry wins on collision."

(mr/set-default-registry!
 (mr/composite-registry
  (mr/fast-registry {:inst (@#'malli.core/-simple-schema {:type :inst :pred inst?})})
  @@#'malli.registry/registry*))
