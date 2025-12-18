(ns schemallic.helpers.schema-registry
  (:require
   [clojure.walk :as walk]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.interop.malli :refer [unwrap-primitives]]))

(def ^:private registry (atom {}))

(defn store-schema
  "Converts a schema to Malli and stores it in the in-memory registry for macro usage."
  [name schema]
  (let [processed (walk/postwalk
                   (fn [x]
                     (if (and (symbol? x)
                              (contains? @registry x))
                       (get @registry x)
                       x))
                   schema)
        m     (schema->malli processed)
        final (unwrap-primitives m)]
    (swap! registry assoc name final)
    final))

(defn get-schema
  "Returns the stored schema by name (read-only access)."
  [name]
  (get @registry name))