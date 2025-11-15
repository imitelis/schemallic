(ns schemallic.interop
  (:require
   [schema.core :as s]))

;; Converts literal values to their corresponding Malli types
;; Supports integer, float, string, and other literals
;; Used for automatically generating Malli schemas from raw values
;; Can be extended for more complex types like boolean or nil
(defn literal->malli [v]
  (cond
    (integer? v) [:int]
    (float? v) [:float]
    (string? v) [:string]
    (boolean? v) [:boolean]
    (keyword? v) [:keyword]
    (symbol? v) [:symbol]
    :else [:any]))

;; Maps schema.core primitive types to Malli keywords  
;; Converts schema.core types like s/Int or s/Str to :int, :string
;; Helps bridge schema-based definitions to Malli schemas
;; Extend this function for custom schema.core types if needed
(defn schema-type [s]
  (cond
    (= s s/Str) :string
    (= s s/Int) :int
    (= s s/Num) number? ;; :float
    (= s s/Bool) :boolean
    (= s s/Keyword) :keyword
    (= s s/Symbol) :symbol
    (= s s/Uuid) uuid? ;; :uuid
    (= s s/Inst) inst? ;; :time/instant
    (= s s/eq) :eq
    (= s s/Any) :any
    :else nil))