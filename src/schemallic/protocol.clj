(ns ^:no-doc schemallic.protocol)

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

(defn convert
  "Convenience: convert a Schema object to Malli via the default converter."
  [s]
  (convert-schema @default-converter s))

(defn wrap
  "Convenience: post-process a Malli form via the default converter."
  [m]
  (wrap-primitives @default-converter m))
