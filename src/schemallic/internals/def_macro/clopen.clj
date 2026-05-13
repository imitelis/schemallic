(ns schemallic.internals.def-macro.clopen
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [ClopenOpts]]))

(s/defn resolve-closed-flag :- s/Bool
  "Determines the value of the :closed flag based on provided options."
  [closed? :- s/Bool]
  (cond
    (some? closed?) closed?
    :else           nil))

(s/defn apply-clopen-flag :- MObject
  "Adds a :closed flag to a Malli :map schema based on :closed or :open metadata.
   
   - ^:closed -> {:closed true}
   - ^:open   -> {:closed false} (optional, open is default)
   - No metadata -> leaves the map as-is (no empty options map added)
  
   Leaves non-map schemas unchanged."
  [schema :- MObject
   & opts :- [s/Any]]
  (let [{:keys [closed?]}
        (s/validate ClopenOpts (apply hash-map opts))]
    (if (and (vector? schema) (= (first schema) :map))
      (let [has-opts? (map? (second schema))
            schema-opts (if has-opts? (second schema) {})
            entries (if has-opts? (drop 2 schema) (drop 1 schema))
            closed-flag (resolve-closed-flag closed?)]
        (if (some? closed-flag)
          (into [:map (assoc schema-opts :closed closed-flag)] entries)
          (if has-opts?
            schema
            (into [:map] entries))))
      schema)))

(s/defn maybe-apply-clopen :- MObject
  "Apply `apply-clopen-flag` if the Var has :closed metadata and the schema is a map."
  [vname :- s/Symbol
   sch   :- MObject]
  (cond
    (and (:closed (meta vname))
         (vector? sch)
         (= (first sch) :map))
    (apply-clopen-flag sch :closed? true)

    (and (:open (meta vname))
         (vector? sch)
         (= (first sch) :map))
    (apply-clopen-flag sch :closed? false)

    :else
    sch))
