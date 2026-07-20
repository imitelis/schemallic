(ns schemallic.types.props)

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

(def numeric-types
  "Set of numeric type keywords."
  #{:int :double :float :num :integer :long})

(def collection-types
  "Set of collection type keywords."
  #{:vector :set :list :sequential})

(def prop-messages
  "Maps prop keys to human-readable message templates.
   Used by wrap-props (stores in [:fn] opts) and malli-schema-message (generates messages).
   Function values accept an optional prop value argument for dynamic messages."
  {:gt          (fn [v] (str "must be greater than " v))
   :lt          (fn [v] (str "must be less than " v))
   :multiple-of (fn [v] (str "must be a multiple of " v))
   :positive    (fn [_] "must be positive")
   :negative    (fn [_] "must be negative")
   :even        (fn [_] "must be even")
   :odd         (fn [_] "must be odd")
   :min-length  (fn [v] (str "must have at least " v " characters"))
   :max-length  (fn [v] (str "must have at most " v " characters"))
   :re          (fn [_] "must match the pattern")
   :starts-with (fn [v] (str "must start with \"" v "\""))
   :ends-with   (fn [v] (str "must end with \"" v "\""))
   :contains    (fn [v] (str "must contain \"" v "\""))
   :lower-case  (fn [_] "must be lowercase")
   :upper-case  (fn [_] "must be uppercase")
   :non-blank   (fn [_] "must not be blank")
   :min-count   (fn [v] (str "must have at least " v " elements"))
   :max-count   (fn [v] (str "must have at most " v " elements"))
   :non-empty   (fn [_] "must not be empty")
   :empty       (fn [_] "must be empty")
   :distinct    (fn [_] "must have distinct elements")
   :sorted      (fn [_] "must be sorted")
   :sorted-desc (fn [_] "must be sorted in descending order")
   :pred        (fn [v] (str "must satisfy " (pr-str v)))})
