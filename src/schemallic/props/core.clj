(ns ^:no-doc schemallic.props.core
  "Prop-key catalogs for schema metadata.

   The single source of truth for which ^:prop metadata keys exist and how
   they classify: type-level vs entry-level, natively-Malli vs wrapper-only,
   and which constraints apply to numeric, string, or collection bases.")

(def type-level-props
  "Property keys that are recognized at the type-node level by Malli or our wrappers.
   Everything else is placed at the entry position (between key and type)."
  #{:min :max :gt :lt :multiple-of :positive :negative :even :odd
    :min-length :max-length :re :lower-case :upper-case :non-blank
    :starts-with :ends-with :contains :min-count :max-count
    :non-empty :empty :distinct :sorted :sorted-desc :pred})

(def native-type-props
  "Properties that Malli validates natively on the type node itself."
  #{:min :max})

(def numeric-props
  "Props that only make sense on numeric types."
  #{:gt :lt :multiple-of :positive :negative :even :odd})

(def string-only-props
  "Props that only make sense on string types."
  #{:min-length :max-length :re :starts-with :ends-with
    :lower-case :upper-case :non-blank})

(def collection-props
  "Props that only make sense on collection types (vector, set, list)."
  #{:min-count :max-count :distinct :sorted :sorted-desc})
