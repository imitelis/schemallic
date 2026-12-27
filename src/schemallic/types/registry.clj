(ns ^:no-doc schemallic.types.registry
  "Malli registry extension.

   Registers the custom :inst and :number types (schema.core primitives with
   no built-in Malli equivalent) and exposes default-malli-registry, a live
   composite over Malli's registry that callers pass as {:registry ...}."
  (:require
   [clojure.set :as set]
   [malli.core :as m]
   [malli.json-schema :as mjs]
   [malli.registry :as mr]))

(def custom-schemas
  "Malli types Schemallic adds on top of the default registry.
   :inst and :number are schema.core primitives with no built-in Malli
   equivalent, so they're registered here as simple predicate schemas."
  {:inst   (m/-simple-schema {:type :inst   :pred inst?})
   :number (m/-simple-schema {:type :number :pred number?})})

(def default-malli-registry
  "Live composite of Schemallic's custom types over Malli's current default
   registry. m/default-registry derefs the registry atom on every lookup, so
   this value never goes stale and, unlike setting the default registry, never
   mutates global state. Pass it as the {:registry ...} option to m/validate,
   m/explain, and malli.generator/generator."
  (mr/composite-registry custom-schemas m/default-registry))

(defmethod mjs/accept :number [_malli_type schema _children _options]
  (merge {:type "number"}
         (-> schema
             m/properties
             (select-keys [:min :max])
             (set/rename-keys {:min :minimum :max :maximum}))))

(defmethod mjs/accept :inst [_malli_type _schema _children _options]
  {:type "string" :format "date-time"})
