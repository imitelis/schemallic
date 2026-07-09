(ns schemallic.comparator.loose
  (:require
   [clojure.set :refer [intersection subset?]]
   [schema.core :as s]
   [schemallic.comparator.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MDebugFn MEqualFn MObject]]))

(s/defn enum-schema-equiv? :- s/Bool
  "Checks if enum schemas are compatible (subset/superset relationship)"
  [m1  :- MObject
   m2  :- MObject
   debug-fn :- MDebugFn]
  (let [vals1 (set (rest m1))
        vals2 (set (rest m2))
        compatible? (or (subset? vals1 vals2)
                        (subset? vals2 vals1))]
    (if compatible?
      true
      (debug-mismatch debug-fn "Enum incompatible:" m1 m2))))

(s/defn map-fields-equiv? :- s/Bool
  "Checks if map fields are compatible (allows extra keys)"
  [m1       :- MObject
   m2       :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [entry->kv (fn [e] [(first e) (last e)])
        map1 (into {} (map entry->kv m1))
        map2 (into {} (map entry->kv m2))
        common-keys (intersection (set (keys map1))
                                  (set (keys map2)))]
    (if (every? (fn [k]
                  (equal-fn (get map1 k) (get map2 k) (inc depth)))
                common-keys)
      true
      (debug-mismatch debug-fn "Map fields mismatch:" m1 m2))))

(s/defn map-schema-equiv? :- s/Bool
  "Compares two map schemas for compatibility, allowing extra keys"
  [m1       :- MObject
   m2       :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [flds1 (rest m1)
        flds2 (rest m2)]
    (map-fields-equiv? flds1 flds2 depth debug-fn equal-fn)))
