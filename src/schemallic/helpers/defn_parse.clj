(ns schemallic.helpers.defn-parse)

(defn parse-args-type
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

(defn parse-return-type
  "Detects and extracts the optional return type from a Schemallic-style arg list."
  [args]
  (if (and (>= (count args) 2) (= :- (first args)))
    [(second args) (drop 2 args)]
    [nil args]))

