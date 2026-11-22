(ns schemallic.fixtures.models-operated.patch
  (:require [schemallic.core :as s]))

(s/def OpsUser   {:id s/Int :name s/Str :email s/Str})
(s/def OpsUpdate {:name s/Keyword :role s/Keyword})

(def patch-sample
  (delay
    [;; Basic patch application
     ["patch adds new field"
      {:id s/Int :name s/Str}
      {:age s/Int}
      [:id :name :age]
      {}]

     ["patch overrides existing"
      {:id s/Int :name s/Str}
      {:id s/Str}
      [:id :name]
      {:id s/Str}]

     ;; Empty schemas
     ["patch with empty - no change"
      {:id s/Int :name s/Str}
      {}
      [:id :name]
      {}]

     ;; Nested map schemas
     ["patch nested map recursively"
      {:user {:id s/Int :name s/Str} :active s/Bool}
      {:user {:id s/Str :email s/Str}}
      [:user :active]
      {}]

     ;; Field addition and override
     ["patch adds and overrides"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Str :role s/Keyword}
      [:id :name :email :role]
      {:id s/Str}]

     ;; Deeply nested schemas
     ["patch deep nested"
      {:a {:b {:c s/Int}}}
      {:a {:b {:c s/Str :d s/Bool}}}
      [:a]
      {}]

     ;; s/def schemas
     ["patch s/def OpsUser with s/def OpsUpdate"
      OpsUser OpsUpdate
      [:id :name :email :role]
      {:name s/Keyword :role s/Keyword}]

     ;; s/def vs plain map
     ["patch plain schema with s/def OpsUpdate"
      {:id s/Int :name s/Str}
      OpsUpdate
      [:id :name :role]
      {:name s/Keyword :role s/Keyword}]

     ["patch s/def OpsUser with plain patch schema"
      OpsUser {:name s/Keyword :role s/Keyword}
      [:id :name :email :role]
      {:name s/Keyword :role s/Keyword}]

     ;; Collection schemas
     ["patch map-of value recursively"
      {:metadata {s/Str {:a s/Int}}}
      {:metadata {s/Keyword {:a s/Str :b s/Bool}}}
      [:metadata]
      {:metadata {s/Keyword {:a s/Str :b s/Bool}}}]

      ;; N/A [ops]: non-map top-level schemas — operators require keyed maps
     ]))
