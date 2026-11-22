(ns ^:no-doc schemallic.operator.core
  "Schema operator API: extend, merge, intersect, patch, and info.

   The public surface of the operator module, implementing schema algebra over
   Malli forms -- malli-extend adds keys, malli-merge overwrites (second wins),
   malli-intersect keeps shared keys, malli-patch layers m2's structure onto
   m1, and malli-info aggregates the collectors. Delegates analysis to
   operator.collect/count, parsing to operator.parsers, and nil-guards to
   operator.guard."
  (:require
   [malli.util :as mu]
   [schema.core :as s]
   [schemallic.checks.malli :refer [both-maps? malli-closed? malli-has-fn? malli-valid?]]
   [schemallic.error.core :refer [raise]]
   [schemallic.operator.collect :refer [collect-all-types* collect-custom-fns*
                                        collect-leaf-types*
                                        collect-optional-keys*
                                        collect-required-keys*
                                        collect-type-counts*]]
   [schemallic.operator.count :refer [count-max-depth* count-nested-maps*
                                      count-total-nodes*]]
   [schemallic.operator.guard :refer [check-not-nil]]
   [schemallic.operator.parsers :refer [entry-by-key extend-map-schema
                                        optional-entry? parse-map-entries
                                        patch-schema]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.registry :as registry]
   [schemallic.types.schema :refer [SInfoMap]]))

(s/defn malli-extend :- MObject
  "Extends a Malli schema with fields from another schema.
   Only adds NEW keys -- existing keys in m1 are never overwritten.
   For nested maps, extends recursively. For non-map schemas,
   returns m1 unchanged (extension is additive by nature --
   you can't add fields to a non-map schema)."
  [m1 :- MObject
   m2 :- MObject]
  (check-not-nil m1 :m1)
  (check-not-nil m2 :m2)
  (extend-map-schema m1 m2))

(s/defn malli-merge :- MObject
  "Merges two Malli schemas, with m2 taking precedence on conflicts.
   Unlike extend, merge overwrites existing keys -- m2's values win
   when both schemas define the same field. For nested maps, merges
   recursively with the same second-wins semantics.
   For non-map inputs, returns m1 unchanged (merging a non-map
   into a map would discard the map structure).
   Accepts an optional registry for resolving custom types during merge."
  ([m1 :- MObject
    m2 :- MObject]
   (malli-merge m1 m2 registry/default-malli-registry))
  ([m1 :- MObject
    m2 :- MObject
    reg :- (s/maybe s/Any)]
   (check-not-nil m1 :m1)
   (check-not-nil m2 :m2)
   (if (both-maps? m1 m2)
     (try
       (mu/merge m1 m2 {:registry (or reg registry/default-malli-registry)})
       (catch Exception e
         (raise :operator/merge-failed
                "Schema merge failed"
                {:m1 m1 :m2 m2}
                e)))
     m1)))

(s/defn malli-intersect :- MObject
  "Intersects two Malli schemas by creating a new schema that represents 
   the common properties and constraints shared between them. 
   
   Primarily designed for map schemas -- recursively keeps only shared keys
   and intersects their value schemas. For non-map schemas, returns m1
   unchanged (intersecting non-map types like :int and :string would
   produce an impossible schema, so the first operand is kept)."
  [m1 :- MObject
   m2 :- MObject]
  (check-not-nil m1 :m1)
  (check-not-nil m2 :m2)
  (letfn [(intersect* [m1 m2]
            (if (both-maps? m1 m2)
              (let [{m1-props :props m1-entries :entries} (parse-map-entries m1)
                    {m2-entries :entries}                 (parse-map-entries m2)
                    entries1 (entry-by-key m1-entries)
                    entries2 (entry-by-key m2-entries)]
                (into (if m1-props [:map m1-props] [:map])
                      (for [[k e1] entries1
                            :let [e2 (get entries2 k)]
                            :when e2]
                        (let [s1             (last e1)
                              s2             (last e2)
                              both-optional  (and (optional-entry? e1)
                                                  (optional-entry? e2))]
                          (if both-optional
                            [(first e1) (second e1) (intersect* s1 s2)]
                            [(first e1) (intersect* s1 s2)])))))
              m1))]
    (intersect* m1 m2)))

(s/defn malli-patch :- MObject
  "Recursively patches m1 with the structure and keys from m2.
  
   If a key exists in both schemas, the value from m2 replaces the value in m1.
   If a key exists only in m2, it is added to m1.
   Map properties (e.g. :closed) from m1 are preserved.

   Works recursively for nested maps and :map-of value schemas. Other schema
   forms are replaced by m2 rather than combinator-recursed.

   Notes: :optional is stripped during recursive patching -- it's structural
   metadata, not a schema property to propagate."
  [m1 :- MObject
   m2 :- MObject]
  (check-not-nil m1 :m1)
  (check-not-nil m2 :m2)
  (patch-schema m1 m2))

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
