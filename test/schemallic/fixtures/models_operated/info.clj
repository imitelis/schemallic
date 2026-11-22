(ns schemallic.fixtures.models-operated.info
  (:require [schemallic.core :as s]))

(s/def OpsUser   {:id s/Int :name s/Str :email s/Str})
(s/def OpsNested {:user {:id s/Int :name s/Str} :active s/Bool})

(def info-sample
  (delay
    [;; Basic structure report
     ["flat required-only schema"
      {:id s/Int :name s/Str :email s/Str}
      {:required-keys #{:id :name :email}
       :optional-keys #{}
       :has-fn? false}]

     ;; Optional key schemas
     ["schema with optional key"
      {:id s/Int :name s/Str (s/optional-key :age) s/Int}
      {:required-keys #{:id :name}
       :optional-keys #{:age}
       :has-fn? false}]

     ;; Predicate schemas
     ["schema with fn pred"
      {:id s/Int :validator (s/pred pos?)}
      {:required-keys #{:id :validator}
       :has-fn? true}]

     ;; Nested map schemas
     ["nested schema"
      {:user {:id s/Int :name s/Str} :active s/Bool}
      {:required-keys #{:user :active :id :name}
       :nested-maps-pos? true
       :has-fn? false}]

     ["deeply nested"
      {:a {:b {:c {:d s/Int}}}}
      {:required-keys #{:a :b :c :d}
       :nested-maps-pos? true
       :has-fn? false}]

     ;; s/def schemas
     ["s/def OpsUser"
      OpsUser
      {:required-keys #{:id :name :email}
       :optional-keys #{}
       :has-fn? false}]

     ["s/def OpsNested"
      OpsNested
      {:required-keys #{:user :active :id :name}
       :nested-maps-pos? true
       :has-fn? false}]

     ;; Empty schemas
     ["empty schema"
      {}
      {:optional-keys #{}
       :has-fn? false}]

      ;; N/A [ops]: non-map top-level schemas — operators require keyed maps
     ]))
