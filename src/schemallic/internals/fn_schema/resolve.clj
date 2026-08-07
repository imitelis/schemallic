(ns ^:no-doc schemallic.internals.fn-schema.resolve
  "Schema type resolution: convert Prismatic Schema types to Malli keywords
   at macro time, or emit runtime conversion forms for complex types."
  (:require
   [schema.core :as s]
   [schemallic.checks.schema :refer [schema-primitive?]]
   [schemallic.transforms.schema :refer [schema->malli-key]]))

(s/defn resolve-symbol :- s/Any
  "Resolve a symbol in the current namespace at macro time.
   Returns the resolved value, or the original symbol if unresolvable."
  [sym :- s/Any]
  (if (symbol? sym)
    (if-let [v (resolve sym)]
      (if (var? v) @v v)
      sym)
    sym))

(s/defn resolve-schema-type :- s/Any
  "Resolve a schema form to either a Malli keyword (primitives) or
   a code form that evaluates to the Malli schema at runtime (complex types).

   Handles:
   - Resolved primitives (s/Int, s/Str, etc.) → keywords
   - Symbols (s/Int inside quoted forms) → resolved then checked
   - Resolved complex types (maps, vectors, etc.) → (convert ...) code
   - Quoted forms ('s/Int, '{:id s/Int}) → unwrapped then resolved"
  [schema-form :- s/Any]
  (let [form (if (and (seq? schema-form) (= 'quote (first schema-form)))
               (second schema-form)
               schema-form)
        resolved (if (symbol? form) (resolve-symbol form) form)
        malli-key (when (schema-primitive? resolved)
                    (schema->malli-key resolved))]
    (or malli-key
        `(schemallic.converter.protocol/convert ~form))))
