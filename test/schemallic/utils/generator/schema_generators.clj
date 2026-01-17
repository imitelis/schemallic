(ns schemallic.utils.generator.schema-generators
  (:require
   [schema.core :as s]
   [schemallic.utils.generator.core :refer [create-rand-int]])
  (:import
   [java.util.regex Pattern]))

(defn stub-gen
  ([_] :stub)
  ([_ _] :stub))

(defn valid-schema-value? [schema]
  (or
   (= schema :stub)
   (map? schema)
   (vector? schema)
   (fn? schema)
   (instance? Pattern schema)
   (= schema s/Str)
   (= schema s/Int)
   (= schema s/Num)
   (= schema s/Bool)
   (= schema s/Keyword)
   (= schema s/Symbol)
   (= schema s/Uuid)
   (= schema s/Inst)
   (= schema s/Any)))

(defn random-schema-at-depth
  [d g]
  (let [safe-rand-int (create-rand-int 42)]
    (cond
      (<= d 0) :atomic
      (= d 1) :atomic
      :else
      (let [child #(random-schema-at-depth (dec d) g)
            n (inc (safe-rand-int 2))
            vec-val (vec (repeatedly n child))
            map-val (into {} (repeatedly n #(vector :k (child))))
            set-val (set (repeatedly n (constantly :atomic)))]
        (rand-nth [:atomic vec-val map-val set-val])))))