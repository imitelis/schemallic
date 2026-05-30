(ns schemallic.fixtures.models-operated.extend
  (:require
   [schemallic.core :as s]))

(s/def OpsUser    {:id s/Int :name s/Str :email s/Str})
(s/def OpsAddress {:street s/Str :city s/Str :country s/Str})

(def extend-sample
  (delay
    [["add single field"
      {:id s/Int :name s/Str}
      {:age s/Int}
      [:age]
      [:id :name]]

     ["add multiple fields"
      {:id s/Int}
      {:name s/Str :email s/Str :age s/Int}
      [:name :email :age]
      [:id]]

     ["conflict ignored - original type preserved"
      {:id s/Int :name s/Str}
      {:id s/Str :role s/Keyword}
      [:role]
      [:id :name]]

     ["extend with address onto user"
      OpsUser
      OpsAddress
      [:street :city :country]
      [:id :name :email]]

     ["extend with empty map - no change"
      {:id s/Int :name s/Str}
      {}
      []
      [:id :name]]

     ["extend nested schema"
      {:user {:id s/Int :name s/Str}}
      {:user {:email s/Str} :active s/Bool}
      [:active]
      [:user]]

     ["extend with set field"
      {:id s/Int}
      {:tags #{s/Keyword}}
      [:tags]
      [:id]]]))
