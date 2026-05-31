(ns schemallic.operator.core
  (:require
   [malli.util :as mu]
   [schema.core :as s]
   [schemallic.checks.malli :refer [malli-closed? malli-has-fn? malli-valid?]]
   [schemallic.operator.collect :refer [collect-all-types* collect-custom-fns*
                                        collect-leaf-types*
                                        collect-optional-keys*
                                        collect-required-keys*
                                        collect-type-counts*]]
   [schemallic.operator.count :refer [count-max-depth* count-nested-maps*
                                      count-total-nodes*]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SInfoMap]]))

(s/defn malli-extend :- MObject
  "Extends a Malli schema by merging it with another schema, allowing for 
   the combination of their properties and constraints. 
   
   Takes two Malli schemas and returns a new schema that incorporates 
   the definitions from both."
  [m1 :- MObject
   m2 :- MObject]
  (mu/merge m1 m2))

(s/defn malli-merge :- MObject
  "Merges two Malli schemas by combining their definitions, allowing for 
   the integration of properties and constraints from both schemas. 
   
   Takes two Malli schemas and returns a new schema that represents the 
   union of their definitions."
  [m1 :- MObject
   m2 :- MObject]
  (mu/merge m1 m2))

(s/defn malli-intersect :- MObject
  "Intersects two Malli schemas by creating a new schema that represents 
   the common properties and constraints shared between them. 
   
   Takes two Malli schemas and returns a new schema that captures the 
   intersection of their definitions."
  [m1 :- MObject
   m2 :- MObject]

  ;; if either isn't a form-like structure, return first
  (if (and (sequential? m1)
           (sequential? m2)
           (= :map (first m1))
           (= :map (first m2)))

    (let [flds1 (into {} (rest m1))
          flds2 (into {} (rest m2))]
      (into
       [:map]
       (for [[k s1] flds1
             :let [s2 (get flds2 k)]
             :when s2]
         [k (malli-intersect s1 s2)])))

    m1))

(s/defn malli-patch :- MObject
  "Recursively patches m1 with the structure and keys from m2.
   If a key exists in both schemas, the value from m2 replaces the value in m1.
   If a key exists only in m2, it is added to m1.
     
   Works recursively for nested schemas."
  [m1 :- MObject
   m2 :- MObject]
  (cond
    ;; Both are :map schemas — merge recursively
    (and (sequential? m1) (sequential? m2)
         (= :map (first m1)) (= :map (first m2)))
    (let [flds1 (into {} (rest m1))
          flds2 (into {} (rest m2))
          patched-fields (merge-with malli-patch flds1 flds2)]
      (into [:map] patched-fields))

    ;; Both are :vector schemas — keep m1's schema but constrain size to seed's size
    (and (sequential? m1) (sequential? m2)
         (= :vector (first m1)) (= :vector (first m2)))
    (let [seed-items (rest m2)
          seed-count (count seed-items)]
      [:vector {:min seed-count :max seed-count} (second m1)])

    ;; m2 is :map but m1 is not — replace with m2
    (and (sequential? m2) (= :map (first m2)))
    m2

    ;; m1 is :map but m2 is not — keep m1
    (and (sequential? m1) (= :map (first m1)))
    m1

    :else
    m2))

(s/defn malli-info :- SInfoMap
  "Generates a comprehensive information map about a given Malli schema, 
   including its validity, structure, keys, types, and behavior by 
   utilizing various helper functions to analyze different aspects of the schema."
  [m :- MObject]
  {:schema
   {:valid?  (malli-valid? m)
    :closed? (malli-closed? m)}

   :structure
   {:total-nodes (count-total-nodes* m)
    :max-depth   (count-max-depth* m)
    :nested-maps (count-nested-maps* m)}

   :keys
   {:required (collect-required-keys* m)
    :optional (collect-optional-keys* m)}

   :types
   {:all    (collect-all-types* m)
    :leaf   (collect-leaf-types* m)
    :counts (collect-type-counts* m)}

   :behavior
   {:has-fn?    (malli-has-fn? m)
    :custom-fns (collect-custom-fns* m)}})
