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
  [s :- MObject
   & opts :- [s/Any]]
  (let [{:keys [closed?]}
        (s/validate ClopenOpts (apply hash-map opts))]
    (if (and (vector? s) (= (first s) :map))
      (let [has-opts? (map? (second s))
            sch-opts (if has-opts? (second s) {})
            flds (if has-opts? (drop 2 s) (drop 1 s))
            closed (resolve-closed-flag closed?)]
        (if (some? closed)
          (into [:map (assoc sch-opts :closed closed)] flds)
          (if has-opts?
            s
            (into [:map] flds))))
      s)))

(s/defn maybe-apply-clopen :- MObject
  "Apply `apply-clopen-flag` if the Var has :closed metadata and the schema is a map."
  [v :- s/Symbol
   s :- MObject]
  (cond
    (and (:closed (meta v))
         (vector? s)
         (= (first s) :map))
    (apply-clopen-flag s :closed? true)

    (and (:open (meta v))
         (vector? s)
         (= (first s) :map))
    (apply-clopen-flag s :closed? false)

    :else
    s))
