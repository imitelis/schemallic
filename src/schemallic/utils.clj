(ns schemallic.utils)

;; Combines a sequence of Malli schema branches into a single schema.
;; - If empty, returns [:any].
;; - If one element, returns that element directly.
;; - Otherwise, wraps them in [:or].
(defn combine-branches
  [branches]
  (cond
    (empty? branches) [:any]
    (= 1 (count branches)) (first branches)
    :else (into [:or] branches)))
