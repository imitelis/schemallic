(ns schemallic.fixtures.models-operated.equal
  (:require [schemallic.core :as s]))

(s/def OpsUser    {:id s/Int :name s/Str :email s/Str})
(s/def OpsAddress {:street s/Str :city s/Str :country s/Str})

(def equal-sample
  (delay
    [;; Basic map equality
     ["identical flat schemas"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Int :name s/Str :email s/Str}
      true]

     ["same s/def schema both sides"
      OpsUser OpsUser
      true]

     ["s/def vs equivalent plain map"
      OpsUser {:id s/Int :name s/Str :email s/Str}
      true]

     ;; Mismatch cases
     ["different value types"
      {:id s/Int :name s/Str}
      {:id s/Str :name s/Str}
      false]

     ["extra field in second"
      {:id s/Int :name s/Str}
      {:id s/Int :name s/Str :age s/Int}
      false]

     ["missing field in second"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Int :name s/Str}
      false]

     ;; Nested map schemas
     ["nested equal schemas"
      {:user {:id s/Int :name s/Str} :active s/Bool}
      {:user {:id s/Int :name s/Str} :active s/Bool}
      true]

     ["nested type mismatch"
      {:user {:id s/Int :name s/Str}}
      {:user {:id s/Str :name s/Str}}
      false]

     ;; Collection schemas
     ["with sets - equal"
      {:id s/Int :tags #{s/Keyword}}
      {:id s/Int :tags #{s/Keyword}}
      true]

     ["with vectors - equal"
      {:id s/Int :items [s/Str]}
      {:id s/Int :items [s/Str]}
      true]

     ;; Optional and maybe schemas
     ["with optional key - equal"
      {:id s/Int :name s/Str (s/optional-key :age) s/Int}
      {:id s/Int :name s/Str (s/optional-key :age) s/Int}
      true]

     ["with maybe - equal"
      {:id s/Int :nickname (s/maybe s/Str)}
      {:id s/Int :nickname (s/maybe s/Str)}
      true]

     ;; Enum schemas
     ["with enum - equal"
      {:id s/Int :status (s/enum :active :inactive :pending)}
      {:id s/Int :status (s/enum :active :inactive :pending)}
      true]

     ;; Regex schemas
     ["same regex pattern both sides"
      #"^a" #"^a"
      true]

     ["different regex patterns"
      #"^a" #"^b"
      false]

     ["regex pattern and regex schema - equal"
      #"^a" [:re #"^a"]
      true]

     ;; Deeply nested schemas
     ["deeply nested equal"
      {:a {:b {:c {:d s/Int}}}}
      {:a {:b {:c {:d s/Int}}}}
      true]

     ["deeply nested mismatch"
      {:a {:b {:c {:d s/Int}}}}
      {:a {:b {:c {:d s/Str}}}}
      false]

     ;; Non-overlapping schemas
     ["completely different schemas"
      OpsUser OpsAddress
      false]

     ;; Empty schemas
     ["empty maps equal"
      {} {}
      true]

     ["one empty one not"
      {} {:id s/Int}
      false]

     ;; Predicate schemas
     ["same predicate both sides"
      {:n (s/pred pos?)}
      {:n (s/pred pos?)}
      true]

     ["different predicates"
      {:n (s/pred pos?)}
      {:n (s/pred neg?)}
      false]

     ["even vs odd predicates"
      {:n (s/pred even?)}
      {:n (s/pred odd?)}
      false]

     ["same constrained predicate"
      {:n (s/constrained s/Int pos?)}
      {:n (s/constrained s/Int pos?)}
      true]

     ["different constrained predicates"
      {:n (s/constrained s/Int pos?)}
      {:n (s/constrained s/Int neg?)}
      false]

     ["anonymous predicate vs named predicate - permissive"
      {:n (s/pred #(> % 0))}
      {:n (s/pred neg?)}
      true]

     ["anonymous predicates are permissive"
      {:n (s/pred #(> % 0))}
      {:n (s/pred #(< % 0))}
      true]

      ;; N/A [ops]: non-map top-level schemas — operators require keyed maps
     ]))
