(ns schemallic.internals.def-macro.registry
  (:require
   [clojure.walk :as walk]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.transform.malli :refer [primitives->malli]]
   [schemallic.types.malli :refer [MalliObject]]
   [schemallic.types.schema :refer [SchemaObject]]))

(def ^:private inner-registry (atom {}))

(s/defn store-schema :- MalliObject
  "Converts a schema to Malli and stores it in the in-memory registry for macro usage."
  [name :- s/Symbol
   schema :- SchemaObject]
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

(s/defn get-schema :- (s/maybe MalliObject)
  "Returns the stored schema by name (read-only access)."
  [name :- s/Symbol]
  (get @inner-registry name))