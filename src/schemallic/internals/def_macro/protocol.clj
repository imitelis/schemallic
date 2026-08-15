(ns ^:no-doc schemallic.internals.def-macro.protocol
  "Registry protocol for the def macro.

   Defines SchemallicRegistry (store/get-schema/resolve-symbols), the
   default-registry atom, and helpers that convert and store schemas."
  (:require
   [schema.core :as s]
   [schemallic.converter.protocol :as p]
   [schemallic.transforms.malli :refer [sym->key]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]]))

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

(def default-registry
  "Atom holding the current SchemallicRegistry implementation.
   Set once during startup by schemallic.internals.def-macro.registry."
  (atom nil))

(s/defn resolve-schema :- MObject
  "Recursively resolves schema references using the default registry."
  [s :- SObject]
  (resolve-symbols @default-registry s))

(s/defn store-schema :- MObject
  "Converts a schema to Malli and stores it in the default registry.
   Registered under both the namespace-qualified and bare symbol, so references
   from the defining namespace stay precise while cross-namespace bare
   references keep working."
  [sym :- s/Symbol
   s :- SObject]
  (let [reg       @default-registry
        resolved  (resolve-schema s)
        m         (p/convert resolved)
        final     (p/wrap m)
        qualified (sym->key sym)]
    (store reg qualified final)
    (when (not= qualified sym)
      (store reg sym final))
    final))

(s/defn lookup-schema :- (s/maybe MObject)
  "Returns the stored schema by name from the default registry."
  [sym :- s/Symbol]
  (get-schema @default-registry sym))

(s/defn reset-default-registry :- (s/eq {})
  "Clears all entries from the default registry. Useful for testing."
  []
  (reset! (:registry @default-registry) {}))
