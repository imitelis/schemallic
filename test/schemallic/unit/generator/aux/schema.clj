(ns schemallic.unit.generator.aux.schema
  (:require
   [schema.core :as s]
   [schemallic.unit.generator.aux.core :refer [seeded-int-gen]]))

(s/defn stub-gen :- s/Any
  ([_arg-1 :- s/Any] :stub)
  ([_arg-1 :- s/Any _arg-2 :- s/Any] :stub))

(s/defn random-schema-at-depth :- s/Schema
  [depth  :- s/Int
   gen-fn :- (s/=> s/Schema s/Int)]
  (let [safe-rand-int (seeded-int-gen 42)]
    (cond
      (<= depth 0) :atomic
      (= depth 1) :atomic
      :else
      (let [child #(random-schema-at-depth (dec depth) gen-fn)
            n (inc (safe-rand-int 2))
            vec-val (vec (repeatedly n child))
            map-val (into {} (repeatedly n #(vector :k (child))))
            set-val (set (repeatedly n (constantly :atomic)))]
        (rand-nth [:atomic vec-val map-val set-val])))))
