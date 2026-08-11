(ns ^:no-doc schemallic.props.malli)

(def numeric-types
  "Set of numeric type keywords."
  #{:int :double :float :num :integer :long :number})

(def collection-types
  "Set of collection type keywords."
  #{:vector :set :list :sequential})

(def map-props
  "Keys that Malli recognizes as :map schema properties.
   Other metadata (e.g. :doc, :version, :author) stays on the var only."
  #{:closed :open :optional :title :description :group})
