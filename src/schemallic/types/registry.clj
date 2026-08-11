(ns ^:no-doc schemallic.types.registry
  (:require
   [malli.core :as m]
   [malli.registry :as mr]))

"Registers :inst and :number as Malli types on top of the default registry.
 Has load-time side effects via set-default-registry! — load order matters."

(mr/set-default-registry!
 (mr/composite-registry
  {:inst   (m/-simple-schema {:type :inst   :pred inst?})
   :number (m/-simple-schema {:type :number :pred number?})}
  (mr/schemas m/default-registry)))
