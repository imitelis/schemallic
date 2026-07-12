(ns schemallic.internals.def-macro.registry
  (:require
   [clojure.walk :as walk]
   [schema.core :as s]
   [schemallic.protocol :as p]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]]))

(defprotocol SchemallicRegistry
  "Protocol for schema storage registries.
   Implementations handle storing and resolving Malli schemas by symbol."
  (store [this sym malli-schema]
    "Store a Malli schema under a symbol key. Returns the stored schema.")
  (get-schema [this sym]
    "Retrieve a stored schema by symbol. Returns nil if not found.")
  (resolve-symbols [this s]
    "Recursively resolve symbol references in a schema using the registry."))

(defrecord SchemallicAtomRegistry [registry]
  SchemallicRegistry
  (store [_this sym malli-schema]
    (swap! registry assoc sym malli-schema)
    malli-schema)

  (get-schema [_this sym]
    (get @registry sym))

  (resolve-symbols [_this s]
    (walk/postwalk
     (fn [v]
       (if (and (symbol? v)
                (contains? @registry v))
         (get @registry v)
         v))
     s)))

(defonce default-registry (->SchemallicAtomRegistry (atom {})))

(def inner-registry
  "Backward-compatible var pointing to the default registry's atom.
   Prefer using the protocol methods on default-registry directly."
  (:registry default-registry))

(s/defn resolve-schema :- MObject
  "Recursively resolves schema references using the default registry."
  [s :- SObject]
  (resolve-symbols default-registry s))

(s/defn store-schema :- MObject
  "Converts a schema to Malli and stores it in the default registry."
  [sym :- s/Symbol
   s :- SObject]
  (let [resolved (resolve-schema s)
        m        (p/convert resolved)
        final    (p/wrap m)]
    (store default-registry sym final)
    final))

(s/defn lookup-schema :- (s/maybe MObject)
  "Returns the stored schema by name from the default registry."
  [sym :- s/Symbol]
  (get-schema default-registry sym))
