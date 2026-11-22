(ns schemallic.fixtures.models-constrained.schema
  "s/def models exercising pydantic-like constraint props end-to-end,
   at increasing complexity (simple, medium, complex).
   Entry metadata (^{:min 18}) is captured at macro time as :schemallic/entry-meta
   and converted to native type props, [:fn] wrappers, or [:re] schemas."
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.helpers.models :as models]))

;; Simple
(s/def SimpleAge
  {:age   ^{:min 18 :max 150} s/Int
   :score ^{:positive true} s/Int})

(s/def SimpleString
  {:username ^{:min-length 3 :max-length 12 :lower-case true} s/Str
   :code     ^{:starts-with "SKU-"} s/Str
   :file     ^{:ends-with ".clj"} s/Str})

(s/def SimpleNumeric
  {:temp    ^{:gt -50 :lt 100} s/Int
   :offset  ^{:negative true} s/Int
   :count   ^{:multiple-of 10} s/Int
   :luck    ^{:odd true} s/Int
   :counter ^{:pred even?} s/Int})

(s/def SimpleBounds
  {:lower ^{:min 0 :max 100 :ge 10} s/Int
   :upper ^{:min 0 :max 100 :le 90} s/Int})

(s/def SimpleDigits
  {:divisor        ^{:min 1 :max 24 :divisor-of 24} s/Int
   :min-digits     ^{:min 0 :max 99999 :min-digits 4} s/Int
   :max-digits     ^{:max-digits 3} s/Int
   :decimal-places ^{:decimal-places 2} s/Num
   :finite         ^{:finite true} s/Num})

(s/def SimpleFormats
  {:code       ^{:pattern "^[A-Z]{2}[0-9]{2}$"} s/Str
   :date       ^{:format :date} s/Str
   :request-id ^{:re #"[0-9a-f-]+"} s/Str
   :blank      ^{:blank true :re #"^$"} s/Str
   :forbidden  ^{:not-contains "test"} s/Str
   :label      ^{:fn models/custom-string-fn} s/Str})

;; Medium
(s/def MediumProduct
  {:name     ^{:min-length 1 :max-length 100} s/Str
   :price    ^{:gt 0} s/Num
   :quantity ^{:min 0} s/Int
   :discount ^{:min 0 :max 1} s/Num
   :tags     ^{:min-count 1 :max-count 5 :distinct true} [s/Keyword]})

(s/def MediumUser
  {:email       ^{:contains "@"} s/Str
   :token       ^{:upper-case true :re #"^[A-Z0-9]{8,}$"} s/Str
   :notes       ^{:non-blank true :max-length 200} s/Str
   :placeholder ^{:empty true} s/Str})

(s/def MediumOrder
  {:order-id ^{:re #"ORD-[0-9]{4}"} s/Str
   :lines    ^{:min-count 1 :distinct true} [^{:gt 0} s/Int]})

(s/def SimpleScores
  {:levels #{^{:min 1 :max 10} s/Int}
   :names  #{^{:min-length 3} s/Str}})

(s/def CollectionMaps
  {:config   ^{:sorted true} {s/Keyword s/Int}
   :counts   ^{:min-count 1 :distinct true} {s/Keyword s/Int}
   :ranking  ^{:sorted-desc true} {s/Keyword s/Int}
   :pairs    ^{:sorted true} [s/Int s/Int]
   :tags     ^{:sorted-desc true} #{s/Keyword}})

(s/def MediumUniqueness
  {:ids     ^{:unique-items true :min-count 1} [s/Keyword]
   :roles   ^{:unique true} [s/Keyword]
   :allowed ^{:contains :ok} [s/Keyword]
   :flags   ^{:not-contains :banned} [s/Keyword]})

(s/def MediumTupleConstraints
  {:ascending  ^{:sorted true :unique-items true} [s/Keyword s/Keyword s/Keyword]
   :descending ^{:sorted-desc true} [s/Int s/Int]
   :bounded    ^{:min-count 2 :max-count 2 :not-contains :skip} [s/Keyword s/Keyword]})

(s/def MediumMapConstraints
  {:ascending  ^{:sorted true} {s/Keyword s/Int}
   :descending ^{:sorted-desc true} {s/Keyword s/Int}
   :limited    ^{:min-count 1 :max-count 3} {s/Keyword s/Int}})

;; Complex
(s/def ComplexUserProfile
  {:profile      {:username ^{:min-length 3 :max-length 20 :re #"^[a-z0-9_]+$"} s/Str
                  :age      ^{:min 13 :max 120} s/Int
                  :emails   ^{:min-count 1 :distinct true} [^{:contains "@"} s/Str]}
   :preferences  {:theme         s/Keyword
                  :notifications s/Bool}
   :score        ^{:gt 0 :even true} s/Int})

(s/def ComplexGameCharacter
  {:name         ^{:starts-with "Hero-" :max-length 30} s/Str
   :level        ^{:min 1 :max 100} s/Int
   :stats        {:health ^{:min 0 :max 100} s/Int
                  :mana   ^{:min 0 :max 100} s/Int}
   :inventory    ^{:non-empty true :distinct true} [s/Str]
   :achievements ^{:sorted true} [s/Int]
   :created      s/Inst})

(s/def ComplexOrder
  {:order-id ^{:starts-with "ORD-" :re #"^ORD-[0-9]{6}$"} s/Str
   :items    ^{:min-count 1} [{:sku      ^{:upper-case true :min-length 3} s/Str
                               :price    ^{:gt 0 :multiple-of 5} s/Int
                               :quantity ^{:min 1 :max 100} s/Int}]
   :total    ^{:gt 0} s/Num
   :coupon   (s/maybe s/Str)
   :tags     ^{:sorted-desc true} [s/Keyword]})
