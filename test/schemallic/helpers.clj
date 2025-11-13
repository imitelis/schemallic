(ns schemallic.helpers)

(defn malli= [a b]
  (cond
    ;; Both are regex patterns - compare their string representations
    (and (instance? java.util.regex.Pattern a)
         (instance? java.util.regex.Pattern b))
    (= (str a) (str b))

    ;; Both are collections - recursively compare elements
    (and (coll? a) (coll? b))
    (and (= (count a) (count b))
         (every? true? (map malli= a b)))

    ;; Otherwise use regular equality
    :else
    (= a b)))