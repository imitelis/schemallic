(ns schemallic.comparer.loose
  (:require
   [clojure.set :refer [intersection subset?]]
   [schema.core :as s]
   [schemallic.comparer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliDebugFn MalliEqualityFn MalliObject]]))

(s/defn enum-schema-equiv? :- s/Bool
  "Checks if enum schemas are compatible (subset/superset relationship)"
  [mal-a    :- MalliObject
   mal-b    :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [values-a (set (rest mal-a))
        values-b (set (rest mal-b))
        compatible? (or (subset? values-a values-b)
                        (subset? values-b values-a))]
    (if compatible?
      true
      (debug-mismatch debug-fn "Enum incompatible:" mal-a mal-b))))

(s/defn map-fields-equiv? :- s/Bool
  "Checks if map fields are compatible (allows extra keys)"
  [fields-a :- MalliObject
   fields-b :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [map-a (into {} (map (fn [[k v]] [k v]) fields-a))
        map-b (into {} (map (fn [[k v]] [k v]) fields-b))
        common-keys (intersection (set (keys map-a))
                                  (set (keys map-b)))]
    (if (every? (fn [key]
                  (equal-fn (get map-a key) (get map-b key) (inc depth)))
                common-keys)
      true
      (debug-mismatch debug-fn "Map fields mismatch:" fields-a fields-b))))

(s/defn map-schema-equiv? :- s/Bool
  "Compares two map schemas for compatibility, allowing extra keys"
  [mal-a    :- MalliObject
   mal-b    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [fields-a (rest mal-a)
        fields-b (rest mal-b)]
    (map-fields-equiv? fields-a fields-b depth debug-fn equal-fn)))