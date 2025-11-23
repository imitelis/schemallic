(ns schemallic.interop.malli
  (:require
   [schema.core :as s]
   [schemallic.helpers.interop :refer [pure-literal-map? pure-literal-set?
                                       pure-literal-vector?]]
   [schemallic.types.malli :refer [MalliLiteral]]
   [schemallic.types.schema :refer [SchemaLiteral]]))

;; Converts literal values to their corresponding Malli types
;; Supports integer, float, string, and other literals
;; Used for automatically generating Malli schemas from raw values
;; Can be extended for more complex types like boolean or nil
(s/defn literal->malli :- MalliLiteral
  [v :- SchemaLiteral]
  (cond
    ;; literal values
    (nil? v) [:= nil]
    (string? v) [:= v]
    (number? v) [:= v]
    (boolean? v) [:= v]
    (keyword? v) [:= v]
    (symbol? v) [:= v]

    ;; malli literals
    (integer? v) [:int]
    (float? v)   [:float]
    (string? v)  [:string]
    (boolean? v) [:boolean]
    (keyword? v) [:keyword]
    (symbol? v)  [:symbol]

    ;; Pure literal collections
    (pure-literal-vector? v) [:= v]
    (pure-literal-set? v) [:= v]
    (pure-literal-map? v) [:= v]

    :else
    (throw (ex-info "Unsupported literal value"
                    {:value v :type (type v)}))))