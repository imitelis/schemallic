(ns ^:no-doc schemallic.internals.def-macro.registry
  (:require
   [clojure.walk :as walk]
   [schema.core :as s]
   [schemallic.converter.protocol :as p]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]]))

(s/defn registry-key :- s/Symbol
  "Namespace-qualify a symbol for registry storage, when possible.
   Returns the symbol unchanged when it is already qualified or *ns* is
   unavailable. Qualifying keys prevents silent collisions when two namespaces
   define the same schema name (e.g. User) with different shapes."
  [sym :- s/Symbol]
  (if (and (symbol? sym)
           (nil? (namespace sym))
           *ns*)
    (symbol (str *ns*) (name sym))
    sym))

(defprotocol SchemallicRegistry
  "Protocol for schema storage registries.
   Implementations handle storing and resolving Malli schemas by symbol.
   Lookups resolve a symbol by preferring its namespace-qualified key (derived
   from *ns*) and falling back to the bare symbol."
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
    (or (get @registry (registry-key sym))
        (get @registry sym)))

  (resolve-symbols [this s]
    (walk/postwalk
     (fn [v]
       (if (symbol? v)
         (if-let [stored (get-schema this v)]
           stored
           v)
         v))
     s)))

(defonce default-registry (->SchemallicAtomRegistry (atom {})))

(s/defn resolve-schema :- MObject
  "Recursively resolves schema references using the default registry."
  [s :- SObject]
  (resolve-symbols default-registry s))

(s/defn store-schema :- MObject
  "Converts a schema to Malli and stores it in the default registry.
   Registered under both the namespace-qualified and bare symbol, so references
   from the defining namespace stay precise while cross-namespace bare
   references keep working."
  [sym :- s/Symbol
   s :- SObject]
  (let [resolved  (resolve-schema s)
        m         (p/convert resolved)
        final     (p/wrap m)
        qualified (registry-key sym)]
    (store default-registry qualified final)
    (when (not= qualified sym)
      (store default-registry sym final))
    final))

(s/defn lookup-schema :- (s/maybe MObject)
  "Returns the stored schema by name from the default registry."
  [sym :- s/Symbol]
  (get-schema default-registry sym))

(s/defn reset-default-registry :- (s/eq {})
  "Clears all entries from the default registry. Useful for testing."
  []
  (reset! (:registry default-registry) {}))
