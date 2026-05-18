(ns schemallic.internals.def-macro.registry
  (:require
   [clojure.walk :as walk]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.transforms.malli :refer [primitives->malli]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]]))

(def ^:private inner-registry (atom {}))

(defn resolve-schema [s]
  (walk/postwalk
   (fn [v]
     (if (and (symbol? v)
              (contains? @inner-registry v))
       (get @inner-registry v)
       v))
   s))

(s/defn store-schema :- MObject
  "Converts a schema to Malli and stores it in the in-memory registry for macro usage."
  [sym :- s/Symbol
   s :- SObject]
  (let [procss (walk/postwalk
                (fn [v]
                  (if (and (symbol? v)
                           (contains? @inner-registry v))
                    (get @inner-registry v)
                    v))
                s)
        m     (schema->malli procss)
        final (primitives->malli m)]
    (swap! inner-registry assoc sym final)
    final))

(s/defn get-schema :- (s/maybe MObject)
  "Returns the stored schema by name (read-only access)."
  [sym :- s/Symbol]
  (get @inner-registry sym))
