(ns schemallic.fixtures.models-operated.patch
  (:require
   [schemallic.core :as s]))

(s/def OpsUser {:id s/Int :name s/Str :email s/Str})

(def patch-sample
  (delay
    [["patch adds new field"
      {:id s/Int :name s/Str}
      {:age s/Int}
      [:id :name :age]
      {}]

     ["patch overrides existing"
      {:id s/Int :name s/Str}
      {:id s/Str}
      [:id :name]
      {:id s/Str}]

     ["patch with empty - no change"
      {:id s/Int :name s/Str}
      {}
      [:id :name]
      {}]

     ["patch nested map recursively"
      {:user {:id s/Int :name s/Str} :active s/Bool}
      {:user {:id s/Str :email s/Str}}
      [:user :active]
      {}]

     ["patch adds and overrides"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Str :role s/Keyword}
      [:id :name :email :role]
      {:id s/Str}]

     ["patch deep nested"
      {:a {:b {:c s/Int}}}
      {:a {:b {:c s/Str :d s/Bool}}}
      [:a]
      {}]]))
