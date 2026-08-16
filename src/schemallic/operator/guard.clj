(ns ^:no-doc schemallic.operator.guard
  "Argument guards for the operator functions.

   check-not-nil raises :operator/nil-schema when a schema argument is nil,
   before any operator core function dereferences it."
  (:require
   [schema.core :as s]
   [schemallic.error.core :refer [raise]]))

(s/defn check-not-nil :- s/Any
  "Throws if v is nil, with a message naming the argument.
   Returns v unchanged when not nil."
  [v :- s/Any
   arg-name :- s/Keyword]
  (when (nil? v)
    (raise :operator/nil-schema
           (str "Schema must not be nil: " arg-name)
           {:arg arg-name :given nil}))
  v)
