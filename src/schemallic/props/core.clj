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
