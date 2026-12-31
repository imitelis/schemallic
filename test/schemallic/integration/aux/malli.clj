(ns schemallic.integration.aux.malli
  (:require
   [clojure.walk :as walk]
   [schemallic.props.core :refer [json-schema-hint-props]]
   [schemallic.props.malli :refer [map-props]])
  (:import [clojure.lang IMeta PersistentArrayMap PersistentHashMap]
           [java.util.regex Pattern]))

(defn sanitize [form]
  (->> form
       (walk/postwalk
        (fn [x]
          (cond
            (fn? x) :fn
            (instance? Pattern x) [:re (str x)]
            (and (map? x)
                 (= x (select-keys x [:line :column])))
            nil
            (and (map? x)
                 (some map-props (keys x)))
            (select-keys x map-props)
            (and (map? x)
                 (some json-schema-hint-props (keys x)))
            (apply dissoc x json-schema-hint-props)
            (and (vector? x)
                 (#{:enum} (first x)))
            (into [(first x)] (sort (rest x)))
            :else x)))
       (walk/postwalk
        (fn [x]
          (if (and (vector? x)
                   (> (count x) 2)
                   (nil? (second x)))
            (into [(first x)] (drop 2 x))
            x)))))

(defn contains-strings?
  [x]
  (cond
    (string? x) true
    (map? x)    (some contains-strings? (vals x))
    (coll? x)   (some contains-strings? x)
    :else       false))

(defn map-schema?
  [schema]
  (and (or (instance? PersistentArrayMap schema)
           (instance? PersistentHashMap schema))
       (seq schema)
       (every? (fn [k]
                 (or (keyword? k)
                     (and (instance? IMeta k)
                          (some? (meta k)))))
               (keys schema))))

(defn closed-object-schema?
  [js]
  (and (= "object" (:type js))
       (= false (:additionalProperties js))))

(defn nested-schemas
  "Return schema and all nested JSON Schema sub-schemas."
  [schema]
  (when (map? schema)
    (into [schema]
          (mapcat nested-schemas
                  (concat (:allOf schema)
                          (:oneOf schema)
                          (:prefixItems schema)
                          [(:items schema) (:additionalProperties schema)]
                          (vals (:properties schema)))))))

(defn matches?
  "Recursive partial/structural match for JSON Schema assertions.
   Functions are treated as predicates over the actual value."
  [expected actual]
  (cond
    (fn? expected) (expected actual)
    (map? expected) (and (map? actual)
                         (= (set (keys expected)) (set (keys actual)))
                         (every? (fn [[k v]] (matches? v (get actual k))) expected))
    :else (= expected actual)))
