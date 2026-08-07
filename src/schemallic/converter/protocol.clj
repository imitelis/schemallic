(ns ^:no-doc schemallic.converter.protocol
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]]))

(defprotocol SchemallicConverter
  "Protocol for converting Prismatic Schema objects to Malli schemas.
   Inverts the dependency: internals depend on this protocol, not on
   the concrete converter implementation."
  (convert-schema [this s]
    "Convert a Schema object to a Malli schema form.")
  (wrap-primitives [this m]
    "Post-process a Malli form by wrapping bare primitives in vectors."))

(def default-converter
  "Atom holding the current SchemallicConverter implementation.
   Set once during startup by schemallic.converter.core."
  (atom nil))

(s/defn convert :- MObject
  "Convenience: convert a Schema object to Malli via the default converter."
  [s :- SObject]
  (convert-schema @default-converter s))

(s/defn wrap :- MObject
  "Convenience: post-process a Malli form via the default converter."
  [m :- MObject]
  (wrap-primitives @default-converter m))
