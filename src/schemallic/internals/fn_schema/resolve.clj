(ns schemallic.internals.fn-schema.resolve
  "Schema type resolution: convert Prismatic Schema types to Malli keywords
   at macro time, or emit runtime conversion forms for complex types."
  (:require
   [schemallic.checks.schema :refer [schema-primitive?]]
   [schemallic.transforms.schema :refer [primitive->type]]))

(defn schema->malli-key
  "Convert a resolved Prismatic Schema type to a Malli keyword at macro time.
   Returns a keyword like :int, :string, :boolean, etc.
   Returns nil for non-primitive types."
  [schema-type]
  (when (schema-primitive? schema-type)
    (first (primitive->type schema-type))))

(defn resolve-symbol
  "Resolve a symbol in the current namespace at macro time.
   Returns the resolved value, or the original symbol if unresolvable."
  [sym]
  (if (symbol? sym)
    (if-let [v (resolve sym)]
      (if (var? v) @v v)
      sym)
    sym))

(defn resolve-schema-type
  "Resolve a schema form to either a Malli keyword (primitives) or
   a code form that evaluates to the Malli schema at runtime (complex types).

   Handles:
   - Resolved primitives (s/Int, s/Str, etc.) → keywords
   - Symbols (s/Int inside quoted forms) → resolved then checked
   - Resolved complex types (maps, vectors, etc.) → (convert ...) code
   - Quoted forms ('s/Int, '{:id s/Int}) → unwrapped then resolved"
  [schema-form]
  (let [form (if (and (seq? schema-form) (= 'quote (first schema-form)))
               (second schema-form)
               schema-form)
        resolved (if (symbol? form) (resolve-symbol form) form)
        malli-key (when (schema-primitive? resolved)
                    (schema->malli-key resolved))]
    (if malli-key
      malli-key
      `(schemallic.protocol/convert ~form))))
