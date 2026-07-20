(ns schemallic.fixtures.models-operated.merge
  (:require
   [schemallic.core :as s]))

(def merge-sample
  (delay
    [["second overrides first on conflict"
      {:id s/Int :name s/Str}
      {:id s/Str}
      [:id]
      []
      [:name]]

     ["adds fields from second"
      {:id s/Int}
      {:name s/Str :email s/Str}
      []
      [:name :email]
      [:id]]

     ["merge user and admin - role type wins from second"
      {:id s/Int :name s/Str :role s/Str}
      {:role s/Keyword :permissions #{s/Keyword}}
      [:role]
      [:permissions]
      [:id :name]]

     ["merge with empty second - no change"
      {:id s/Int :name s/Str}
      {}
      []
      []
      [:id :name]]

     ["merge with empty first"
      {}
      {:id s/Int :name s/Str}
      []
      [:id :name]
      []]

     ["full overlap - second wins all"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Str :name s/Keyword :email s/Bool}
      [:id :name :email]
      []
      []]]))
