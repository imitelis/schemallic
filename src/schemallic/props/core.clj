(ns ^:no-doc schemallic.props.core
  "Prop-key catalogs for schema metadata.

   The single source of truth for which ^:prop metadata keys exist and how
   they classify: type-level vs entry-level, natively-Malli vs wrapper-only,
   and which constraints apply to numeric, string, or collection bases.")

(def type-level-props
  "Property keys that are recognized at the type-node level by Malli or our wrappers.
   Everything else is placed at the entry position (between key and type)."
  #{:min :max :gt :lt :ge :le :multiple-of :positive :negative :even :odd
    :pattern :max-digits :decimal-places
    :min-length :max-length :re :lower-case :upper-case :non-blank
    :starts-with :ends-with :contains :min-count :max-count
    :non-empty :empty :distinct :unique-items :sorted :sorted-desc :pred})

(def native-type-props
  "Properties that Malli validates natively on the type node itself."
  #{:min :max})

(def numeric-props
  "Props that only make sense on numeric types."
  #{:gt :lt :multiple-of :positive :negative :even :odd
    :max-digits :decimal-places})

(def string-only-props
  "Props that only make sense on string types."
  #{:min-length :max-length :re :pattern :starts-with :ends-with
    :lower-case :upper-case :non-blank})

(def collection-props
  "Props that only make sense on collection types (vector, set, list)."
  #{:min-count :max-count :distinct :unique-items :sorted :sorted-desc})

(def pydantic-alias-props
  "Map of pydantic-style alias prop keys to the canonical schemallic prop they
   normalize to. :ge/:le are inclusive bounds (alias :min/:max, which Malli
   validates natively); :unique-items aliases :distinct."
  {:ge           :min
   :le           :max
   :unique-items :distinct})
