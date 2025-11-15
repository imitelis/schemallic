(ns schemallic.helpers.malli
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObj]]))

;; Combines a sequence of Malli schema branches into a single schema.
;; - If empty, returns [:any].
;; - If one element, returns that element directly.
;; - Otherwise, wraps them in [:or].
(s/defn combine-branches :- MalliObj
  [branches :- [MalliObj]]
  (cond
    (empty? branches) [:any]
    (= 1 (count branches)) (first branches)
    :else (into [:or] branches)))
