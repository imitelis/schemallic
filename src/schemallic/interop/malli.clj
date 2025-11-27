(ns schemallic.interop.malli
  (:require
   [schema.core :as s]
   [schemallic.predicates.malli :refer [pure-literal-collection?]]
   [schemallic.types.malli :refer [MalliLiteral]]
   [schemallic.types.schema :refer [SchemaLiteral]]))

(s/defn literal->malli :- MalliLiteral
  [v :- SchemaLiteral]
  "Convert EDN scalar literals to Malli literal-equality schemas.
   Non-EDN values (instants, dates, files, collections, records, etc.) are rejected.
   Only simple immutable values allowed (string, number, boolean, keyword, symbol, uuid, nil)."
  (cond
    (or (string? v)
        (number? v)
        (boolean? v)
        (keyword? v)
        (symbol? v))
    [:= v]

    ;; Pure literal collections (no Schema objects inside)
    (and (coll? v) (pure-literal-collection? v))
    [:fn #(= % v)]

    :else
    (throw (ex-info "Unsupported literal value"
                    {:value v :type (type v)}))))