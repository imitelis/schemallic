(ns schemallic.helpers.defn-macro)

;; Helper functions for defn macro
(defn parse-args
  "Parse typed arguments from vector like [x :- s/Int y :- s/Str]"
  [arg-vec]
  (loop [remaining arg-vec
         specs []]
    (if (< (count remaining) 3)
      specs
      (let [[name arrow type & rest] remaining]
        (if (= arrow :-)
          (recur rest (conj specs {:name name :type type}))
          (recur (drop 1 remaining) specs))))))