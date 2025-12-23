(ns schemallic.utils.generator
  (:import
   [schema.core OptionalKey]))

(defn valid-schema-key?
  [k]
  (or (keyword? k)
      (symbol? k)
      (instance? OptionalKey k)))

(defn max-depth
  [x]
  (cond
    (or (map? x) (vector? x) (set? x))
    (if (empty? x)
      1
      (inc (apply max (map max-depth (if (map? x) (vals x) x)))))
    :else 1))

(def stub-gen
  (fn
    ([_] :stub)
    ([_ _] :stub)))