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
    (and (sequential? m1) (sequential? m2)
         (= :map (first m1)) (= :map (first m2)))
    (let [m1-fields (filter vector? (rest m1))
          m2-fields (filter vector? (rest m2))
          entry->kv (fn [entry] [(first entry) entry])
          flds1     (into {} (map entry->kv m1-fields))
          flds2     (into {} (map entry->kv m2-fields))
          patched   (merge-with
                     (fn [e1 e2]
                       (let [k    (first e1)
                             ;; drop :optional when seed supplies this key
                             opts (when (= 3 (count e1))
                                    (let [o (dissoc (second e1) :optional)]
                                      (when (seq o) o)))
                             s1   (last e1)
                             s2   (last e2)
                             ps   (malli-patch s1 s2)]
                         (if opts [k opts ps] [k ps])))
                     flds1 flds2)]
      (into [:map] (vals patched)))

    (and (sequential? m1) (sequential? m2)
         (= :map-of (first m1)) (= :map-of (first m2)))
    (let [props?  (fn [s] (and (>= (count s) 4) (map? (nth s 1))))
          key-idx (fn [s] (if (props? s) 2 1))
          val-idx (fn [s] (if (props? s) 3 2))
          m1-val  (nth m1 (val-idx m1) nil)
          m2-key  (nth m2 (key-idx m2) nil)
          m2-val  (nth m2 (val-idx m2) nil)]
      (if (and m1-val m2-key m2-val)
        [:map-of m2-key (malli-patch m1-val m2-val)]
        m1))

    :else m2))  ;; seed wins — preserves [:= val] and resolves :or branches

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
