(ns schemallic.types
  (:require
   [schema.core :as s]))

(def vector-schema-types
  #{s/Str s/Int s/Num s/Bool s/Uuid s/Keyword})

(def vector-malli-types
  #{:int :float :string :boolean :keyword :symbol :uuid :time/instant :eq :any})

