(ns schemallic.unit.generator.aux.core
  (:require
   [schema.core :as s])
  (:import
   [java.util Random]
   [schema.core OptionalKey]))

(s/defn valid-sch-key? :- s/Bool
  [sch-key :- s/Any]
  (or (keyword? sch-key)
      (symbol? sch-key)
      (instance? OptionalKey sch-key)))

(s/defn seeded-int-gen
  :- (s/=> s/Int s/Int)
  [seed :- s/Int]
  (let [rng (Random. seed)]
    (fn [bound] (.nextInt rng bound))))

(s/defn max-depth :- s/Int
  [value :- s/Any]
  (cond
    (vector? value)
    (if (empty? value) 1 (inc (apply max (map max-depth value))))

    (map? value)
    (if (empty? value) 1 (inc (apply max (map max-depth (vals value)))))

    (set? value)
    (if (empty? value)
      1
      (if (every? #(or (contains? #{s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any s/Inst nil} %) (not (coll? %))) value)
        1
        (inc (apply max (map max-depth value)))))

    :else 1))
