(ns ^:no-doc schemallic.operator.guard
  (:require
   [schema.core :as s]))

(s/defn check-not-nil :- s/Any
  "Throws if v is nil, with a message naming the argument.
   Returns v unchanged when not nil."
  [v :- s/Any
   arg-name :- s/Keyword]
  (when (nil? v)
    (throw (ex-info (str "Schema must not be nil: " arg-name)
                    {:arg arg-name :given nil})))
  v)
