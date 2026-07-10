(ns schemallic.pplay
  (:require
   [malli.core :as m]
   [malli.error :as me]
   [schema.core :as s]
   [schemallic.converter.core]
   [schemallic.protocol :as p]))

(comment

  ;; ==========================================================================
  ;; ^{:min 18} s/Int — how it flows now
  ;; ==========================================================================

  ;; 1. Macro time: extract-entry-metadata captures ^{:min 18} from the symbol
  ;;    s/Int before evaluation, stores in :schemallic/entry-meta on the map.
  ;;
  ;; 2. resolve-schema preserves :schemallic/entry-meta (postwalk keeps map meta).
  ;;
  ;; 3. handle-map* reads entry-meta, passes to entry->malli.
  ;;
  ;; 4. entry->malli calls merge-type-props which:
  ;;    - Puts :min, :max directly on the type node → [:int {:min 18}]
  ;;    - Wraps non-native props (:gt, :even, :min-length, etc.) as :fn
  ;;
  ;; Result: [:map [:age [:int {:min 18}]]] — validates correctly.

  (def sch (p/convert {:age ^{:min 18} s/Int}))
  ;; => [:map {:closed true} [:age [:int {:min 18}]]]

  (m/validate sch {:age 5})    ;; => false
  (m/validate sch {:age 20})   ;; => true
  (me/humanize (m/explain sch {:age 5}))
  ;; => {:age ["should be at least 18"]}

  ;; ==========================================================================
  ;; Non-native props become :fn constraints
  ;; ==========================================================================

  (def sch2 (p/convert {:x ^{:positive true :even true} s/Int}))
  ;; => [:map {:closed true} [:x [:and :int [:fn ...] [:fn ...]]]]

  (m/validate sch2 {:x 4})    ;; => true
  (m/validate sch2 {:x -2})   ;; => false (not positive)
  (m/validate sch2 {:x 3})    ;; => false (not even)

  (def sch3 (p/convert {:name ^{:re #"^[A-Z]" :min-length 3} s/Str}))
  (m/validate sch3 {:name "Alice"})     ;; => true
  (m/validate sch3 {:name "Al"})        ;; => false (too short)
  (m/validate sch3 {:name "bob"})       ;; => false (no uppercase)

  ;; Malli-native :min/:max dispatched per type:
  (def multi (p/convert {:age ^{:min 0 :max 150} s/Int
                         :name ^{:min 1 :max 100} s/Str}))
  ;; :min on int = value >= 0, :min on string = length >= 1
  ;; :max on int = value <= 150, :max on string = length <= 100

  (m/validate multi {:age 25 :name "Alice"})     ;; => true
  (m/validate multi {:age -1 :name "Alice"})     ;; => false (age < 0)
  (m/validate multi {:age 25 :name ""})          ;; => false (name too short)

  ;; ==========================================================================
  ;; Combined example — Pydantic-like experience
  ;; ==========================================================================

  (s/def User {:id ^{:min 1 :positive true} s/Int
               :name ^{:min 1 :max 50 :re #"^[A-Z][a-z]*$"} s/Str
               :age ^{:min 0 :max 150} s/Int})

  (m/validate User {:id 1 :name "Alice" :age 30})    ;; => true
  (m/validate User {:id -5 :name "Alice" :age 30})    ;; => false (:min + :positive)
  (m/validate User {:id 1 :name "alice" :age 30})     ;; => false (:re)
  (m/validate User {:id 1 :name "Alice" :age 200})    ;; => false (:max)
  )
