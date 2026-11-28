(ns schemallic.fixtures.models-operated.equiv
  (:require [schemallic.core :as s]))

(s/def OpsUser {:id s/Int :name s/Str :email s/Str})

(def equiv-sample
  (delay
    [;; Basic map equivalence
     ["same schema is equiv to itself"
      OpsUser OpsUser
      true]

     ["target has extra fields - still equiv"
      {:id s/Int :name s/Str}
      {:id s/Int :name s/Str :age s/Int :email s/Str}
      true]

     ["target missing fields - shared keys match, still equiv"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Int :name s/Str}
      true]

     ;; Mismatch cases
     ["type mismatch on shared key - not equiv"
      {:id s/Int :name s/Str}
      {:id s/Str :name s/Str}
      false]

     ;; Nested map schemas
     ["nested - source fields present in target"
      {:user {:id s/Int :name s/Str}}
      {:user {:id s/Int :name s/Str :email s/Str} :meta s/Bool}
      true]

     ["nested - shared nested keys match"
      {:user {:id s/Int :name s/Str :email s/Str}}
      {:user {:id s/Int :name s/Str}}
      true]

     ;; Empty source schema
     ["empty source is equiv to anything"
      {}
      {:id s/Int :name s/Str}
      true]

     ;; Predicate schemas
     ["same predicate - equiv"
      {:n (s/pred pos?)}
      {:n (s/pred pos?)}
      true]

     ["different predicate on shared key - not equiv"
      {:n (s/pred pos?)}
      {:n (s/pred neg?)}
      false]

     ["same constrained predicate - equiv"
      {:n (s/constrained s/Int pos?)}
      {:n (s/constrained s/Int pos?)}
      true]

     ["different constrained predicates - not equiv"
      {:n (s/constrained s/Int pos?)}
      {:n (s/constrained s/Int neg?)}
      false]

     ["anonymous predicate vs named predicate - equiv (permissive)"
      {:n (s/pred #(> % 0))}
      {:n (s/pred neg?)}
      true]

     ["anonymous predicates are permissive - equiv"
      {:n (s/pred #(> % 0))}
      {:n (s/pred #(< % 0))}
      true]

     ;; Collection schemas
     ["with sets - equiv"
      {:id s/Int :tags #{s/Keyword}}
      {:id s/Int :tags #{s/Keyword}}
      true]

     ["with sets mismatch - not equiv"
      {:id s/Int :tags #{s/Keyword}}
      {:id s/Int :tags #{s/Str}}
      false]

     ["with vectors - equiv"
      {:id s/Int :items [s/Str]}
      {:id s/Int :items [s/Str]}
      true]

     ["with vectors mismatch - not equiv"
      {:id s/Int :items [s/Str]}
      {:id s/Int :items [s/Int]}
      false]

     ;; Optional and maybe schemas
     ["with optional key - equiv"
      {:id s/Int :name s/Str (s/optional-key :age) s/Int}
      {:id s/Int :name s/Str (s/optional-key :age) s/Int}
      true]

     ["optional key type mismatch - not equiv"
      {:id s/Int (s/optional-key :age) s/Int}
      {:id s/Int (s/optional-key :age) s/Str}
      false]

     ["with maybe - equiv"
      {:id s/Int :nickname (s/maybe s/Str)}
      {:id s/Int :nickname (s/maybe s/Str)}
      true]

     ["maybe mismatch - not equiv"
      {:id s/Int :nickname (s/maybe s/Str)}
      {:id s/Int :nickname (s/maybe s/Int)}
      false]

     ;; Enum schemas
     ["with enum - equiv"
      {:id s/Int :status (s/enum :active :inactive)}
      {:id s/Int :status (s/enum :active :inactive)}
      true]

     ["enum with extra values - equiv"
      {:id s/Int :status (s/enum :active :inactive)}
      {:id s/Int :status (s/enum :active :inactive :pending)}
      true]

     ["disjoint enums - not equiv"
      {:id s/Int :status (s/enum :active)}
      {:id s/Int :status (s/enum :inactive :pending)}
      false]

     ;; Regex schemas
     ["same regex pattern both sides - equiv"
      #"^a" #"^a"
      true]

     ["different regex patterns - not equiv"
      #"^a" #"^b"
      false]

     ["regex pattern and regex schema - equiv"
      #"^a" [:re #"^a"]
      true]

     ;; Deeply nested schemas
     ["deeply nested equiv"
      {:a {:b {:c {:d s/Int}}}}
      {:a {:b {:c {:d s/Int} :extra s/Str} :meta s/Bool}}
      true]

     ["deeply nested mismatch - not equiv"
      {:a {:b {:c {:d s/Int}}}}
      {:a {:b {:c {:d s/Str}}}}
      false]

     ;; Empty schemas
     ["empty maps equiv"
      {} {}
      true]

     ["non-empty source vs empty target - equiv"
      {:id s/Int}
      {}
      true]

      ;; N/A [ops]: non-map top-level schemas — operators require keyed maps
     ]))
