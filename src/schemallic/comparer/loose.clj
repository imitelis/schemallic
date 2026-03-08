(ns schemallic.comparer.loose
  (:require
   [clojure.set :refer [intersection subset?]]
   [schema.core :as s]
   [schemallic.comparer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliDebugFn MalliEqualityFn MalliObject]]))

(s/defn enum-schema-equiv? :- s/Bool
  "Checks if enum schemas are compatible (subset/superset relationship)"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   debug-fn :- MalliDebugFn]
  (let [values-1 (set (rest malli-1))
        values-2 (set (rest malli-2))
        compatible? (or (subset? values-1 values-2)
                        (subset? values-2 values-1))]
    (if compatible?
      true
      (debug-mismatch debug-fn "Enum incompatible:" malli-1 malli-2))))

(s/defn map-fields-equiv? :- s/Bool
  "Checks if map fields are compatible (allows extra keys)"
  [fields-1 :- MalliObject
   fields-2 :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [map-1 (into {} (map (fn [[k v]] [k v]) fields-1))
        map-2 (into {} (map (fn [[k v]] [k v]) fields-2))
        common-keys (intersection (set (keys map-1))
                                  (set (keys map-2)))]
    (if (every? (fn [key]
                  (equal-fn (get map-1 key) (get map-2 key) (inc depth)))
                common-keys)
      true
      (debug-mismatch debug-fn "Map fields mismatch:" fields-1 fields-2))))

(s/defn map-schema-equiv? :- s/Bool
  "Compares two map schemas for compatibility, allowing extra keys"
  [malli-1    :- MalliObject
   malli-2    :- MalliObject
   depth    :- s/Int
   debug-fn :- MalliDebugFn
   equal-fn :- MalliEqualityFn]
  (let [fields-1 (rest malli-1)
        fields-2 (rest malli-2)]
    (map-fields-equiv? fields-1 fields-2 depth debug-fn equal-fn)))