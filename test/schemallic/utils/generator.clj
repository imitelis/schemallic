(ns schemallic.utils.generator
  (:require
   [schema.core :as s])
  (:import
   [java.util Random]
   [java.util.regex Pattern]
   [schema.core OptionalKey]))

(defn valid-schema-key?
  [k]
  (or (keyword? k)
      (symbol? k)
      (instance? OptionalKey k)))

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

(defn max-depth [x]
  (cond
    (vector? x)
    (if (empty? x) 1 (inc (apply max (map max-depth x))))

    (map? x)
    (if (empty? x) 1 (inc (apply max (map max-depth (vals x)))))

    (set? x)
    (if (empty? x)
      1
      (if (every? #(or (contains? #{s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any s/Inst nil} %) (not (coll? %))) x)
        1
        (inc (apply max (map max-depth x)))))

    :else 1))

(defn stub-gen
  ([_] :stub)
  ([_ _] :stub))

(defn create-rand-int
  [seed]
  (let [rng (Random. seed)]
    (fn [n] (.nextInt rng n))))

(defn random-edn-at-depth
  [depth]
  (let [safe-rand-int (create-rand-int 42)]
    (cond
      (<= depth 0) :atomic
      (= depth 1) :atomic
      :else
      (let [child #(random-edn-at-depth (dec depth))
            n (+ 1 (safe-rand-int 2))
            vec-val (vec (repeatedly n child))
            map-val (into {} (repeatedly n #(vector :k (child))))
            set-val (set (repeatedly n (constantly :atomic)))]
        (rand-nth [:atomic vec-val map-val set-val])))))

(defn random-schema-at-depth
  [d g]
  (let [safe-rand-int (create-rand-int 42)]
    (cond
      (<= d 0) :atomic
      (= d 1) :atomic
      :else
      (let [child #(random-schema-at-depth (dec d) g)
            n (+ 1 (safe-rand-int 2))
            vec-val (vec (repeatedly n child))
            map-val (into {} (repeatedly n #(vector :k (child))))
            set-val (set (repeatedly n (constantly :atomic)))]
        (rand-nth [:atomic vec-val map-val set-val])))))