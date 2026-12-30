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
  ^{:json-schema/expected
    {:age {:minimum 18 :maximum 150}
     :score {:exclusiveMinimum 0}}}
  {:age   ^{:min 18 :max 150} s/Int
   :score ^{:positive true} s/Int})

(s/def SimpleString
  ^{:json-schema/expected
    {:username {:minLength 3 :maxLength 12 :pattern "^[^A-Z]*$"}
     :code {:pattern some?}
     :file {:pattern some?}}}
  {:username ^{:min-length 3 :max-length 12 :lower-case true} s/Str
   :code     ^{:starts-with "SKU-"} s/Str
   :file     ^{:ends-with ".clj"} s/Str})

(s/def SimpleNumeric
  ^{:json-schema/expected
    {:temp {:exclusiveMinimum -50 :exclusiveMaximum 100}
     :offset {:exclusiveMaximum 0}
     :count {:multipleOf 10}
     :luck {:not {:multipleOf 2}}
     :counter {:x-schemallic-props {:pred some?}}}}
  {:temp    ^{:gt -50 :lt 100} s/Int
   :offset  ^{:negative true} s/Int
   :count   ^{:multiple-of 10} s/Int
   :luck    ^{:odd true} s/Int
   :counter ^{:pred even?} s/Int})

(s/def SimpleBounds
  ^{:json-schema/expected {:lower {:minimum 10 :maximum 100}
                           :upper {:minimum 0 :maximum 90}}}
  {:lower ^{:min 0 :max 100 :ge 10} s/Int
   :upper ^{:min 0 :max 100 :le 90} s/Int})

(s/def SimpleDigits
  ^{:json-schema/expected
    {:divisor {:minimum 1 :maximum 24
               :x-schemallic-props {:divisor-of "must be a divisor of 24"}}
     :min-digits {:minimum 0 :maximum 99999
                  :x-schemallic-props {:min-digits "must have at least 4 digits"}}
     :max-digits {:x-schemallic-props {:max-digits "must have at most 3 digits"}}
     :decimal-places {:x-schemallic-props {:decimal-places "must have at most 2 decimal places"}}
     :finite {:x-schemallic-props {:finite "must be a finite number"}}}}
  {:divisor        ^{:min 1 :max 24 :divisor-of 24} s/Int
   :min-digits     ^{:min 0 :max 99999 :min-digits 4} s/Int
   :max-digits     ^{:max-digits 3} s/Int
   :decimal-places ^{:decimal-places 2} s/Num
   :finite         ^{:finite true} s/Num})

(s/def SimpleFormats
  ^{:json-schema/expected
    {:code {:pattern some?}
     :date {:pattern some? :format "date"}
     :request-id {:pattern some?}
     :blank {:pattern some? :allOf [{:pattern "^\\s*$"}]}
     :forbidden {:not {:type "string" :pattern ".*test.*"}}
     :label {:x-schemallic-props {:fn some?}}}}
  {:code       ^{:pattern "^[A-Z]{2}[0-9]{2}$"} s/Str
   :date       ^{:format :date} s/Str
   :request-id ^{:re #"[0-9a-f-]+"} s/Str
   :blank      ^{:blank true :re #"^$"} s/Str
   :forbidden  ^{:not-contains "test"} s/Str
   :label      ^{:fn models/custom-string-fn} s/Str})

;; Medium
(s/def MediumProduct
  ^{:json-schema/expected
    {:name {:minLength 1 :maxLength 100}
     :price {:exclusiveMinimum 0}
     :quantity {:minimum 0}
     :discount {:minimum 0 :maximum 1}
     :tags {:minItems 1 :maxItems 5 :uniqueItems true}}}
  {:name     ^{:min-length 1 :max-length 100} s/Str
   :price    ^{:gt 0} s/Num
   :quantity ^{:min 0} s/Int
   :discount ^{:min 0 :max 1} s/Num
   :tags     ^{:min-count 1 :max-count 5 :distinct true} [s/Keyword]})

(s/def MediumUser
  ^{:json-schema/expected
    {:email {:pattern some?}
     :token {:pattern some? :allOf [{:pattern "^[^a-z]*$"}]}
     :notes {:maxLength 200 :pattern "(?s)^.*\\S.*$"}
     :placeholder {:maxLength 0}}}
  {:email       ^{:contains "@"} s/Str
   :token       ^{:upper-case true :re #"^[A-Z0-9]{8,}$"} s/Str
   :notes       ^{:non-blank true :max-length 200} s/Str
   :placeholder ^{:empty true} s/Str})

(s/def MediumOrder
  ^{:json-schema/expected
    {:order-id {:pattern some?}
     :lines {:minItems 1 :uniqueItems true :exclusiveMinimum 0}}}
  {:order-id ^{:re #"ORD-[0-9]{4}"} s/Str
   :lines    ^{:min-count 1 :distinct true} [^{:gt 0} s/Int]})

(s/def SimpleScores
  ^{:json-schema/expected
    {:levels {:minimum 1 :maximum 10 :uniqueItems true}
     :names {:minLength 3 :uniqueItems true}}}
  {:levels #{^{:min 1 :max 10} s/Int}
   :names  #{^{:min-length 3} s/Str}})

(s/def CollectionMaps
  ^{:json-schema/expected
    {:config {:x-schemallic-props {:sorted "must be sorted"}}
     :counts {:minItems 1 :uniqueItems true}
     :ranking {:x-schemallic-props {:sorted-desc "must be sorted in descending order"}}
     :pairs {:x-schemallic-props {:sorted "must be sorted"}}
     :tags {:uniqueItems true
            :x-schemallic-props {:sorted-desc "must be sorted in descending order"}}}}
  {:config   ^{:sorted true} {s/Keyword s/Int}
   :counts   ^{:min-count 1 :distinct true} {s/Keyword s/Int}
   :ranking  ^{:sorted-desc true} {s/Keyword s/Int}
   :pairs    ^{:sorted true} [s/Int s/Int]
   :tags     ^{:sorted-desc true} #{s/Keyword}})

(s/def MediumUniqueness
  ^{:json-schema/expected
    {:ids {:minItems 1 :uniqueItems true}
     :roles {:uniqueItems true}
     :allowed {:x-schemallic-props {:contains "must contain \":ok\""}}
     :flags {:x-schemallic-props {:not-contains "must not contain \":banned\""}}}}
  {:ids     ^{:unique-items true :min-count 1} [s/Keyword]
   :roles   ^{:unique true} [s/Keyword]
   :allowed ^{:contains :ok} [s/Keyword]
   :flags   ^{:not-contains :banned} [s/Keyword]})

(s/def MediumTupleConstraints
  ^{:json-schema/expected
    {:ascending {:uniqueItems true
                 :x-schemallic-props {:sorted "must be sorted"}}
     :descending {:x-schemallic-props {:sorted-desc "must be sorted in descending order"}}
     :bounded {:minItems 2 :maxItems 2
               :x-schemallic-props {:not-contains "must not contain \":skip\""}}}}
  {:ascending  ^{:sorted true :unique-items true} [s/Keyword s/Keyword s/Keyword]
   :descending ^{:sorted-desc true} [s/Int s/Int]
   :bounded    ^{:min-count 2 :max-count 2 :not-contains :skip} [s/Keyword s/Keyword]})

(s/def MediumMapConstraints
  ^{:json-schema/expected
    {:ascending {:x-schemallic-props {:sorted "must be sorted"}}
     :descending {:x-schemallic-props {:sorted-desc "must be sorted in descending order"}}
     :limited {:minItems 1 :maxItems 3}}}
  {:ascending  ^{:sorted true} {s/Keyword s/Int}
   :descending ^{:sorted-desc true} {s/Keyword s/Int}
   :limited    ^{:min-count 1 :max-count 3} {s/Keyword s/Int}})

;; Complex
(s/def ComplexUserProfile
  ^{:json-schema/expected
    {:profile {:minLength 3 :maxLength 20 :pattern some?
               :minimum 13 :maximum 120 :minItems 1 :uniqueItems true}
     :score {:exclusiveMinimum 0 :multipleOf 2}}}
  {:profile      {:username ^{:min-length 3 :max-length 20 :re #"^[a-z0-9_]+$"} s/Str
                  :age      ^{:min 13 :max 120} s/Int
                  :emails   ^{:min-count 1 :distinct true} [^{:contains "@"} s/Str]}
   :preferences  {:theme         s/Keyword
                  :notifications s/Bool}
   :score        ^{:gt 0 :even true} s/Int})

(s/def ComplexGameCharacter
  ^{:json-schema/expected
    {:name {:pattern some? :maxLength 30}
     :level {:minimum 1 :maximum 100}
     :stats {:minimum 0 :maximum 100}
     :inventory {:minItems 1 :uniqueItems true}
     :achievements {:x-schemallic-props {:sorted "must be sorted"}}
     :created {:format "date-time"}}}
  {:name         ^{:starts-with "Hero-" :max-length 30} s/Str
   :level        ^{:min 1 :max 100} s/Int
   :stats        {:health ^{:min 0 :max 100} s/Int
                  :mana   ^{:min 0 :max 100} s/Int}
   :inventory    ^{:non-empty true :distinct true} [s/Str]
   :achievements ^{:sorted true} [s/Int]
   :created      s/Inst})

(s/def ComplexOrder
  ^{:json-schema/expected
    {:order-id {:pattern some?}
     :items {:minItems 1 :minLength 3 :multipleOf 5 :pattern "^[^a-z]*$"
             :exclusiveMinimum 0 :minimum 1 :maximum 100}
     :total {:exclusiveMinimum 0}
     :tags {:x-schemallic-props {:sorted-desc "must be sorted in descending order"}}}}
  {:order-id ^{:starts-with "ORD-" :re #"^ORD-[0-9]{6}$"} s/Str
   :items    ^{:min-count 1} [{:sku      ^{:upper-case true :min-length 3} s/Str
                               :price    ^{:gt 0 :multiple-of 5} s/Int
                               :quantity ^{:min 1 :max 100} s/Int}]
   :total    ^{:gt 0} s/Num
   :coupon   (s/maybe s/Str)
   :tags     ^{:sorted-desc true} [s/Keyword]})
