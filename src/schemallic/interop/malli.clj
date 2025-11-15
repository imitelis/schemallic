(ns schemallic.interop.malli
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliLiteral]]
   [schemallic.types.schema :refer [SchemaLiteral]]))

;; Converts literal values to their corresponding Malli types
;; Supports integer, float, string, and other literals
;; Used for automatically generating Malli schemas from raw values
;; Can be extended for more complex types like boolean or nil
(s/defn literal->malli :- MalliLiteral
  [v :- SchemaLiteral]
  (cond
    (integer? v) [:int]
    (float? v)   [:float]
    (string? v)  [:string]
    (boolean? v) [:boolean]
    (keyword? v) [:keyword]
    (symbol? v)  [:symbol]
    :else        [:any]))