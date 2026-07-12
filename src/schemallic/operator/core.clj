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
  "Extends a Malli schema with fields from another schema.
   Only adds NEW keys -- existing keys in m1 are never overwritten.
   For nested maps, extends recursively. For non-map schemas,
   returns m1 unchanged (extension is additive by nature)."
  [m1 :- MObject
   m2 :- MObject]
  (letfn [(extend* [m1 m2]
            (if (and (sequential? m1) (sequential? m2)
                     (= :map (first m1)) (= :map (first m2)))
              (let [m1-fields (filter vector? (rest m1))
                    m2-fields (filter vector? (rest m2))
                    flds1     (into {} (map (fn [e] [(first e) e]) m1-fields))
                    flds2     (into {} (map (fn [e] [(first e) e]) m2-fields))
                    ;; The second element is either an opts map
                    ;; (like {:closed true}) or the first field entry.
                    ;; Checking if it's a map tells us which.
                    opts      (when (map? (second m1)) (second m1))
                    base      (if opts [:map opts] [:map])]
                (into base
                      (concat
                       (for [[k e1] flds1]
                         (if-let [e2 (get flds2 k)]
                           (let [s1 (last e1)
                                 s2 (last e2)]
                             (if (and (sequential? s1) (sequential? s2)
                                      (= :map (first s1)) (= :map (first s2)))
                               (let [extended (extend* s1 s2)]
                                 ;; An entry is either [k schema] or [k {:opts} schema].
                                 ;; Three elements means the opts map is present -- keep it.
                                 (if (= 3 (count e1))
                                   [(first e1) (second e1) extended]
                                   [(first e1) extended]))
                               e1))
                           e1))
                       (for [e2 m2-fields
                             :when (not (contains? flds1 (first e2)))]
                         e2))))
              m1))]
    (when (nil? m1)
      (throw (ex-info "Schema must not be nil" {:arg :m1 :given nil})))
    (when (nil? m2)
      (throw (ex-info "Schema must not be nil" {:arg :m2 :given nil})))
    (extend* m1 m2)))

(s/defn malli-merge :- MObject
  "Merges two Malli schemas, with m2 taking precedence on conflicts.
   Unlike extend, merge overwrites existing keys -- m2's values win
   when both schemas define the same field. For nested maps, merges
   recursively with the same second-wins semantics.

   Notes: Delegates to malli.util/merge instead of a custom merge because
   mu/merge also handles non-map schemas (returns m2) and nested
   :and/:or/:maybe combinators."
  [m1 :- MObject
   m2 :- MObject]
  (when (nil? m1)
    (throw (ex-info "Schema must not be nil" {:arg :m1 :given nil})))
  (when (nil? m2)
    (throw (ex-info "Schema must not be nil" {:arg :m2 :given nil})))
  (try
    (mu/merge m1 m2)
    (catch Exception e
      (throw (ex-info "Schema merge failed"
                      {:m1 m1 :m2 m2}
                      e)))))

(s/defn malli-intersect :- MObject
  "Intersects two Malli schemas by creating a new schema that represents 
   the common properties and constraints shared between them. 
    
   Takes two Malli schemas and returns a new schema that captures the 
   intersection of their definitions."
  [m1 :- MObject
   m2 :- MObject]
  (letfn [(intersect* [m1 m2]
            (if (and (sequential? m1) (sequential? m2)
                     (= :map (first m1)) (= :map (first m2)))
              ;; The second element is either an opts map or the first field entry -- same ambiguity as extend.
              (let [props     (when (and (>= (count m1) 2) (map? (second m1)))
                                (second m1))
                    entries   (filter vector? (rest m1))
                    flds1     (into {} (map (fn [e] [(first e) e]) entries))
                    entries   (filter vector? (rest m2))
                    flds2     (into {} (map (fn [e] [(first e) e]) entries))]
                (into
                 (if props [:map props] [:map])
                 ;; Only keep keys that exist in both schemas (that's the intersection).
                 (for [[k e1] flds1
                       :let [e2 (get flds2 k)]
                       :when e2]
                   (let [s1 (last e1)
                         s2 (last e2)
                         ;; Required wins: only optional if BOTH entries are optional.
                         opt1 (= 3 (count e1))
                         opt2 (= 3 (count e2))
                         both-optional (and opt1 opt2)]
                     (if both-optional
                       [(first e1) (second e1) (intersect* s1 s2)]
                       [(first e1) (intersect* s1 s2)])))))
              m1))]
    (when (nil? m1)
      (throw (ex-info "Schema must not be nil" {:arg :m1 :given nil})))
    (when (nil? m2)
      (throw (ex-info "Schema must not be nil" {:arg :m2 :given nil})))
    (intersect* m1 m2)))

(s/defn malli-patch :- MObject
  "Recursively patches m1 with the structure and keys from m2.
  
   If a key exists in both schemas, the value from m2 replaces the value in m1.
   If a key exists only in m2, it is added to m1.
   Map properties (e.g. :closed) from m1 are preserved.
         
   Works recursively for nested schemas.

   Notes: :optional is stripped during recursive patching -- it's structural
   metadata, not a schema property to propagate."
  [m1 :- MObject
   m2 :- MObject]
  (letfn [(patch* [m1 m2]
            (cond
              ;; :map -- per-key merge: m2 keys overwrite m1 keys.
              (and (sequential? m1) (sequential? m2)
                   (= :map (first m1)) (= :map (first m2)))
              (let [props   (when (and (>= (count m1) 2) (map? (second m1)))
                              (second m1))
                    m1-fields (filter vector? (rest m1))
                    m2-fields (filter vector? (rest m2))
                    entry->kv (fn [entry] [(first entry) entry])
                    flds1     (into {} (map entry->kv m1-fields))
                    flds2     (into {} (map entry->kv m2-fields))
                    patched   (merge-with
                               (fn [e1 e2]
                                 (let [k    (first e1)
                                       opts (when (= 3 (count e1))
                                              (let [o (dissoc (second e1) :optional)]
                                                (when (seq o) o)))
                                       s1   (last e1)
                                       s2   (last e2)
                                       ps   (patch* s1 s2)]
                                   (if opts [k opts ps] [k ps])))
                               flds1 flds2)]
                (if props
                  (into [:map props] (vals patched))
                  (into [:map] (vals patched))))

              ;; :map-of comes in two shapes: [:map-of k v] and [:map-of {:props} k v].
              ;; We need the right index for key and value in both cases.
              (and (sequential? m1) (sequential? m2)
                   (= :map-of (first m1)) (= :map-of (first m2)))
              (let [props?  (fn [s] (and (>= (count s) 4) (map? (nth s 1))))
                    ;; Without props: [:map-of k v]       -- key at index 1, val at index 2
                    ;; With props:    [:map-of {:x} k v]  -- key at index 2, val at index 3
                    key-idx (fn [s] (if (props? s) 2 1))
                    val-idx (fn [s] (if (props? s) 3 2))
                    m1-val  (nth m1 (val-idx m1) nil)
                    m2-key  (nth m2 (key-idx m2) nil)
                    m2-val  (nth m2 (val-idx m2) nil)]
                ;; Use m2's key schema (adopt the stricter one),
                ;; recurse patch into just the value schema.
                (if (and m1-val m2-key m2-val)
                  [:map-of m2-key (patch* m1-val m2-val)]
                  m1))

              ;; m2 wins the fallback -- handles [:= val] literals and :or branches.
              :else m2))]
    (when (nil? m1)
      (throw (ex-info "Schema must not be nil" {:arg :m1 :given nil})))
    (when (nil? m2)
      (throw (ex-info "Schema must not be nil" {:arg :m2 :given nil})))
    (patch* m1 m2)))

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
