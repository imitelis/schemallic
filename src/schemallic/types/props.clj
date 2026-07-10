(ns schemallic.types.props)

(def type-level-props
  "Property keys that are recognized at the type-node level by Malli or our wrappers.
   Everything else is placed at the entry position (between key and type)."
  #{:min :max :gt :lt :multiple-of :positive :negative :even :odd
    :min-length :max-length :re :lower-case :upper-case :non-blank
    :min-count :max-count :distinct :sorted :pred})

(def native-type-props
  "Properties that Malli validates natively on the type node itself."
  #{:min :max})
