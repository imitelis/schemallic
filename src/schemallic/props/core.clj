(ns ^:no-doc schemallic.props.core
  "Prop-key catalogs for schema metadata.

   The single source of truth for which ^:prop metadata keys exist and how
   they classify: type-level vs entry-level, natively-Malli vs wrapper-only,
   and which constraints apply to numeric, string, or collection bases.")

(def type-level-props
  "Property keys that are recognized at the type-node level by Malli or our wrappers.
   Everything else is placed at the entry position (between key and type)."
  #{:min :max :gt :lt :ge :le :multiple-of :positive :negative :even :odd
    :pattern :max-digits :decimal-places :divisor-of :min-digits :finite
    :min-length :max-length :re :lower-case :upper-case :non-blank
    :starts-with :ends-with :contains :not-contains :min-count :max-count
    :non-empty :empty :distinct :unique-items :unique :sorted :sorted-desc :pred :fn :blank :format})

(def native-type-props
  "Properties that Malli validates natively on the type node itself."
  #{:min :max})

(def numeric-props
  "Props that only make sense on numeric types."
  #{:gt :lt :ge :le :multiple-of :positive :negative :even :odd
    :max-digits :decimal-places :divisor-of :min-digits :finite})

(def string-only-props
  "Props that only make sense on string types."
  #{:min-length :max-length :re :pattern :starts-with :ends-with
    :lower-case :upper-case :non-blank :blank :format})

(def collection-props
  "Props that only make sense on collection types (vector, set, list)."
  #{:min-count :max-count :distinct :unique-items :unique :sorted :sorted-desc})

(def pydantic-alias-props
  "Map of pydantic-style alias prop keys to the canonical schemallic prop they
   normalize to. :unique-items aliases :distinct.
   **Note:** `:ge`/`:le` are not aliases -- they are independent first-class props
   (wrapper-based, with custom messages) alongside native `:min`/`:max`."
  {:unique-items :distinct})

(def json-schema-prop-map
  "Maps schemallic props whose value carries directly over to a JSON Schema keyword.
   Keys are canonical prop names; pydantic aliases are normalized first."
  {:min-length  :json-schema/minLength
   :max-length  :json-schema/maxLength
   :min-count   :json-schema/minItems
   :max-count   :json-schema/maxItems
   :distinct    :json-schema/uniqueItems
   :unique      :json-schema/uniqueItems
   :gt          :json-schema/exclusiveMinimum
   :ge          :json-schema/minimum
   :lt          :json-schema/exclusiveMaximum
   :le          :json-schema/maximum
   :multiple-of :json-schema/multipleOf})

(def json-schema-const-hints
  "Props whose JSON Schema keyword has a fixed value rather than the prop value."
  {:positive {:json-schema/exclusiveMinimum 0}
   :negative {:json-schema/exclusiveMaximum 0}
   :even     {:json-schema/multipleOf 2}
   :odd      {:json-schema/not {:multipleOf 2}}})

(def json-schema-pattern-hints
  "String props expressible as JSON Schema pattern keywords."
  {:blank "^\\s*$"
   :non-blank "(?s)^.*\\S.*$"
   :lower-case "^[^A-Z]*$"
   :upper-case "^[^a-z]*$"})

(def json-schema-formats
  "Pydantic :format keywords that also exist as standard JSON Schema formats."
  #{:email :uuid :uri :url :date :date-time :time :ipv4 :ipv6})

(def json-schema-format-names
  "Overrides where the pydantic format name differs from JSON Schema."
  {:url "uri"})

(def json-schema-re-props
  "Props converted to [:re] schemas on string bases by string-constraint->re."
  #{:re :pattern :starts-with :ends-with :contains :format})

(def json-schema-vendor-props
  "Props with no standard JSON Schema / OpenAPI 3.0 equivalent.
   Their humanized messages are emitted under :x-schemallic-props."
  #{:finite :divisor-of :min-digits :max-digits :decimal-places
    :sorted :sorted-desc :pred :fn})

(def json-schema-vendor-prop-names
  "CamelCase JSON Schema names used as keys inside :x-schemallic-props."
  {:finite         :finite
   :divisor-of     :divisorOf
   :min-digits     :minDigits
   :max-digits     :maxDigits
   :decimal-places :decimalPlaces
   :sorted         :sorted
   :sorted-desc    :sortedDesc
   :contains       :contains
   :not-contains   :notContains
   :pred           :pred
   :fn             :fn})

(def json-schema-hint-props
  "Set of :json-schema/* hint keys emitted by Schemallic."
  #{:json-schema/minLength :json-schema/maxLength
    :json-schema/minItems :json-schema/maxItems
    :json-schema/uniqueItems :json-schema/minimum :json-schema/maximum
    :json-schema/exclusiveMinimum :json-schema/exclusiveMaximum
    :json-schema/multipleOf :json-schema/format
    :json-schema/pattern :json-schema/not :json-schema/allOf
    :json-schema/x-schemallic-props})

(def json-schema-direct-props
  "Prop keys handled directly by json-schema-hints."
  (into (set (concat (keys json-schema-prop-map)
                     (keys json-schema-const-hints)
                     (keys json-schema-pattern-hints)
                     json-schema-vendor-props))
        [:format :non-empty :empty :not-contains]))
