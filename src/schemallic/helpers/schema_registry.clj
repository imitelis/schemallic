(ns schemallic.helpers.schema-registry
  (:require
   [clojure.walk :as walk]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.interop.malli :refer [unwrap-primitives]]))

(def ^:private registry {})

(defn register-schema!
  "Registers a schema under a name, converting it to a Malli schema and unwrapping primitives."
  [name schema]
  (let [registry registry
        processed (walk/postwalk
                   (fn [x]
                     (if (and (symbol? x)
                              (contains? registry x))
                       (get registry x)
                       x))
                   schema)
        m     (schema->malli processed)
        final (unwrap-primitives m)]
    (alter-var-root #'registry assoc name final)
    final))