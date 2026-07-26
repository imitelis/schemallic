(ns ^:no-doc schemallic.types.registry
  (:require
   [malli.core :as m]
   [malli.registry :as mr]))

"Registers :inst as a Malli type on top of the default registry.
 Has load-time side effects via set-default-registry! — load order matters."

(mr/set-default-registry!
 (mr/composite-registry
  {:inst (m/-simple-schema {:type :inst :pred inst?})}
  (mr/schemas m/default-registry)))
