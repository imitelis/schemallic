(ns schemallic.utils.generator.edn-generators
  (:require
   [schemallic.utils.generator.core :refer [create-rand-int]]))

(defn random-edn-at-depth
  [depth]
  (let [safe-rand-int (create-rand-int 42)]
    (cond
      (<= depth 0) :atomic
      (= depth 1) :atomic
      :else
      (let [child #(random-edn-at-depth (dec depth))
            n (inc (safe-rand-int 2))
            vec-val (vec (repeatedly n child))
            map-val (into {} (repeatedly n #(vector :k (child))))
            set-val (set (repeatedly n (constantly :atomic)))]
        (rand-nth [:atomic vec-val map-val set-val])))))
