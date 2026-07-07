(ns schemallic.unit.generator.aux.edn
  (:require
   [schema.core :as s]
   [schemallic.checks.base :refer [atomic-value?]]
   [schemallic.unit.generator.aux.core :refer [seeded-int-gen]]))

(s/defn random-edn-at-depth :- {s/Keyword s/Any}
  [depth :- s/Int]
  (let [safe-rand-int (seeded-int-gen 42)]
    (cond
      (<= depth 0) :atomic
      (= depth 1)
      (let [n (inc (safe-rand-int 2))
            child (constantly :atomic)]
        (rand-nth [:atomic
                   (vec (repeatedly n child))
                   (into {} (repeatedly n #(vector :k (child))))
                   (set (repeatedly n child))]))
      :else
      (let [child #(random-edn-at-depth (dec depth))
            n (inc (safe-rand-int 2))
            vec-val (vec (repeatedly n child))
            map-val (into {} (repeatedly n #(vector :k (child))))
            set-val (set (repeatedly n (constantly :atomic)))]
        (rand-nth [:atomic vec-val map-val set-val])))))

(s/defn all-atomic? :- s/Bool
  [v :- s/Any]
  (every? atomic-value?
          (cond (map? v)    (vals v)
                (coll? v)   (seq v)
                :else       [v])))
