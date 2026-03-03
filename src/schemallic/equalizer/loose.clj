(ns schemallic.equalizer.loose
  (:require
   [clojure.set :refer [intersection subset?]]
   [schema.core :as s]
   [schemallic.equalizer.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MalliObject]]))

(s/defn enum-schema-equiv? :- s/Bool
  "Checks if enum schemas are compatible (subset/superset relationship)"
  [a b debug-fn]
  (let [values-a (set (rest a))
        values-b (set (rest b))
        compatible? (or (subset? values-a values-b)
                        (subset? values-b values-a))]

    (if compatible?
      true
      (debug-mismatch debug-fn "Enum incompatible:" a b))))

(s/defn map-fields-equiv? :- s/Bool
  "Checks if map fields are compatible (allows extra keys)"
  [fields-a fields-b depth _ equal-fn]
  (let [map-a (into {} (map (fn [[k v]] [k v]) fields-a))
        map-b (into {} (map (fn [[k v]] [k v]) fields-b))
        common-keys (intersection (set (keys map-a))
                                  (set (keys map-b)))]

    (every? (fn [key]
              (equal-fn (get map-a key) (get map-b key) (inc depth)))
            common-keys)))

(s/defn map-schema-equiv? :- s/Bool
  "Compares two map schemas for compatibility, allowing extra keys"
  [a :- MalliObject
   b :- MalliObject
   depth :- s/Int
   debug-fn :- (s/pred fn?)
   equal-fn :- (s/=> s/Bool MalliObject MalliObject s/Int)]
  (let [fields-a (rest a)
        fields-b (rest b)]
    (map-fields-equiv? fields-a fields-b depth debug-fn equal-fn)))