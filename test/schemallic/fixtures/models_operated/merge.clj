(ns schemallic.fixtures.models-operated.merge
  (:require [schemallic.core :as s]))

(s/def OpsUser  {:id s/Int :name s/Str :email s/Str})
(s/def OpsAdmin {:name s/Keyword :role s/Keyword :permissions #{s/Keyword}})

(def merge-sample
  (delay
    [;; Basic conflict resolution
     ["second overrides first on conflict"
      {:id s/Int :name s/Str}
      {:id s/Str}
      [:id]
      []
      [:name]]

     ;; New-key addition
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

     ;; Empty schemas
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

     ;; Full overlap
     ["full overlap - second wins all"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Str :name s/Keyword :email s/Bool}
      [:id :name :email]
      []
      []]

     ;; s/def schemas
     ["merge s/def OpsUser with s/def OpsAdmin"
      OpsUser OpsAdmin
      [:name]
      [:role :permissions]
      [:id :email]]

     ["merge s/def OpsAdmin with s/def OpsUser"
      OpsAdmin OpsUser
      [:name]
      [:id :email]
      [:role :permissions]]

     ;; s/def vs plain map
     ["merge s/def OpsUser with plain patch schema"
      OpsUser {:name s/Keyword :role s/Keyword}
      [:name]
      [:role]
      [:id :email]]

     ;; Nested map schemas
     ["nested merge conflict - inner keys overridden by second"
      {:user {:id s/Int :name s/Str} :active s/Bool}
      {:user {:id s/Str :name s/Keyword :email s/Str}}
      [:user]
      []
      [:active]]

      ;; N/A [ops]: non-map top-level schemas — operators require keyed maps
     ]))
