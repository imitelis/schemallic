(ns ^:no-doc schemallic.props.malli
  "Malli-aligned prop sets and type keywords.

   Which type keywords are numeric/collection (and therefore accept the
   numeric/collection props) and which keys Malli recognizes as :map schema
   properties.")

(def numeric-types
  "Set of numeric type keywords.
   :num/:integer are not registered Malli types and are intentionally absent;
   s/Num converts to [:number]."
  #{:int :double :float :long :number})

(def collection-types
  "Set of collection type keywords, including map, map-of, and tuple so the
   collection props (:min-count, :max-count, :distinct, :sorted,
   :sorted-desc, :contains, :non-empty, :empty) are accepted on them."
  #{:vector :set :list :sequential :map :map-of :tuple})

(def map-props
  "Keys that Malli recognizes as :map schema properties.
   `:doc` is copied to var metadata; other metadata such as :version and :author
   is dropped."
  #{:closed :open :optional :title :description :group})
