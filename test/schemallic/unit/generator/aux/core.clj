(ns schemallic.unit.generator.aux.core
  (:require
   [schema.core :as s])
  (:import
   [java.util Random]
   [schema.core OptionalKey]))

(defn valid-schema-key?
  [k]
  (or (keyword? k)
      (symbol? k)
      (instance? OptionalKey k)))

(defn create-rand-int
  [seed]
  (let [rng (Random. seed)]
    (fn [n] (.nextInt rng n))))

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
