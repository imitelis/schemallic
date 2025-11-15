(ns schemallic.helpers.malli)

;; Combines a sequence of Malli schema branches into a single schema.
;; - If empty, returns [:any].
;; - If one element, returns that element directly.
;; - Otherwise, wraps them in [:or].
(defn combine-branches
  [b]
  (cond
    (empty? b) [:any]
    (= 1 (count b)) (first b)
    :else (into [:or] b)))