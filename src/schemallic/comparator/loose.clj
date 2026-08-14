(ns ^:no-doc schemallic.comparator.loose
  "Permissive (equiv) comparisons used by malli-equiv?.

   Compares enums as subset/superset and map fields over common keys only,
   allowing extra keys and values in either schema."
  (:require
   [clojure.set :refer [intersection subset?]]
   [schema.core :as s]
   [schemallic.comparator.debug :refer [debug-mismatch]]
   [schemallic.comparator.recursive :refer [field-values-equal?]]
   [schemallic.transforms.malli :refer [entries->map]]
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
  (let [map1 (entries->map m1)
        map2 (entries->map m2)
        common-keys (intersection (set (keys map1))
                                  (set (keys map2)))]
    (field-values-equal? common-keys map1 map2 depth debug-fn equal-fn)))

(s/defn map-schema-equiv? :- s/Bool
  "Compares two map schemas for compatibility, allowing extra keys"
  [m1       :- MObject
   m2       :- MObject
   depth    :- s/Int
   debug-fn :- MDebugFn
   equal-fn :- MEqualFn]
  (let [entries1 (rest m1)
        entries2 (rest m2)]
    (map-fields-equiv? entries1 entries2 depth debug-fn equal-fn)))
