(ns schemallic.checks.malli
  (:require
   [schema.core :as s]))

(s/defn malli-symbol? :- s/Bool
  "Detect if a symbol is a Malli schema."
  [sym :- s/Symbol]
  (and (symbol? sym)
       (or (.startsWith (str sym) "m/")
           (.contains (str sym) "malli"))))
