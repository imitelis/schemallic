(ns schemallic.internals.def-macro.registry
  (:require
   [clojure.walk :as walk]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.transformers.malli :refer [primitives->malli]]))

(def ^:private inner-registry (atom {}))

(defn store-schema
  "Converts a schema to Malli and stores it in the in-memory registry for macro usage."
  [name schema]
  (let [processed (walk/postwalk
                   (fn [x]
                     (if (and (symbol? x)
                              (contains? @inner-registry x))
                       (get @inner-registry x)
                       x))
                   schema)
        m     (schema->malli processed)
        final (primitives->malli m)]
    (swap! inner-registry assoc name final)
    final))

(defn get-schema
  "Returns the stored schema by name (read-only access)."
  [name]
  (get @inner-registry name))