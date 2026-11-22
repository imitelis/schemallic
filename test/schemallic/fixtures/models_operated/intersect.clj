(ns schemallic.fixtures.models-operated.intersect
  (:require [schemallic.core :as s]))

(s/def OpsUser {:id s/Int :name s/Str :email s/Str})

(def intersect-sample
  (delay
    [;; Basic shared-key selection
     ["shared single key"
      {:id s/Int :name s/Str}
      {:id s/Str :email s/Str}
      [:id]
      [:name :email]]

     ["no shared keys - empty result"
      {:id s/Int :name s/Str}
      {:street s/Str :city s/Str}
      []
      [:id :name :street :city]]

     ["full overlap"
      {:id s/Int :name s/Str}
      {:id s/Str :name s/Keyword}
      [:id :name]
      []]

     ["user and admin shared fields"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Int :name s/Str :role s/Keyword}
      [:id :name]
      [:email :role]]

     ;; Nested map schemas
     ["nested schemas shared key"
      {:user {:id s/Int :name s/Str} :active s/Bool}
      {:user {:id s/Int :email s/Str} :created s/Inst}
      [:user]
      [:active :created]]

     ;; Non-overlapping schemas
     ["product and order no overlap"
      {:sku s/Str :price s/Num}
      {:order_id s/Str :total s/Num}
      []
      [:sku :price :order_id :total]]

     ;; s/def schemas
     ["intersect with itself - full result"
      OpsUser OpsUser
      [:id :name :email]
      []]

     ;; Empty schemas
     ["empty schema intersect - no shared keys"
      {}
      {:id s/Int}
      []
      [:id]]

     ;; s/def vs plain map
     ["s/def schema intersect plain map"
      OpsUser
      {:id s/Int :role s/Keyword}
      [:id]
      [:name :email :role]]

      ;; N/A [ops]: non-map top-level schemas — operators require keyed maps
     ]))
