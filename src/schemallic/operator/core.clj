(ns schemallic.operator.core
  (:require
   [malli.util :as mu]
   [schema.core :as s]
   [schemallic.checks.malli :refer [malli-closed? malli-has-fn? malli-valid?]]
   [schemallic.converter.core :refer [schema->malli]]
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
  (mu/merge m1 (schema->malli m2)))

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

#_(s/defn schema-patch :- MObject
    "Patches a Prismatic Schema by updating specific fields with new type definitions.
   Takes a base schema map and a patch map, returns the schema with updated field types."
    [base-schema :- s/Schema
     patch :- {s/Keyword s/Schema}]
    (merge base-schema patch))

#_(s/defn malli-patch :- MObject
    "Patches a schema by converting to Malli, then updating specific fields.
     Takes a Prismatic Schema and patch map, returns updated Malli schema."
    [base-schema :- s/Schema
     patch :- {s/Keyword s/Schema}]
    (let [patched-schema (schema-patch base-schema patch)]
      (schema->malli patched-schema)))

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
