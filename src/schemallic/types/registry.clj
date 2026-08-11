(ns ^:no-doc schemallic.types.registry
  (:require
   [malli.core :as m]
   [malli.registry :as mr]))

(def custom-schemas
  "Malli types Schemallic adds on top of the default registry.
   :inst and :number are schema.core primitives with no built-in Malli
   equivalent, so they're registered here as simple predicate schemas.
   Consumers can re-register exactly these two types in their own registry
   instead of relying on this namespace's global side effect (see below)."
  {:inst   (m/-simple-schema {:type :inst   :pred inst?})
   :number (m/-simple-schema {:type :number :pred number?})})

;; Load-time side effect: this namespace swaps Malli's global registry once, at
;; require time, so every converted schema can use :inst/:number. Because
;; set-default-registry! mutates process-global state, load order decides who
;; wins when other code sets the registry too. To avoid the global side effect
;; entirely:
;;   - Register the two custom types in your own registry, e.g.
;;       (mr/set-default-registry! (mr/composite-registry custom-schemas
;;                                                         (mr/schemas m/default-registry)))
;;   - Or pass an explicit {:registry ...} option to m/validate / m/generate for
;;     sandboxed use without touching the default registry.

(mr/set-default-registry!
 (mr/composite-registry custom-schemas (mr/schemas m/default-registry)))
