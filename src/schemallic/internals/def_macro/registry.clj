(ns ^:no-doc schemallic.internals.def-macro.registry
  "Atom-backed registry implementation for the def macro.

   Implements SchemallicRegistry over an atom and installs it as the
   default-registry at load time."
  (:require
   [clojure.walk :as walk]
   [schemallic.internals.def-macro.protocol :as protocol :refer [SchemallicRegistry]]
   [schemallic.transforms.malli :refer [sym->key]]))

(defrecord SchemallicAtomRegistry [registry]
  SchemallicRegistry
  (store [_this sym malli-schema]
    (swap! registry assoc sym malli-schema)
    malli-schema)

  (get-schema [_this sym]
    (or (get @registry (sym->key sym))
        (get @registry sym)))

  (resolve-symbols [this s]
    (walk/postwalk
     (fn [v]
       (if (symbol? v)
         (if-let [stored (protocol/get-schema this v)]
           stored
           v)
         v))
     s)))

(when (nil? @protocol/default-registry)
  (reset! protocol/default-registry (->SchemallicAtomRegistry (atom {}))))
