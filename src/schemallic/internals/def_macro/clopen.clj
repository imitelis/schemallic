(ns schemallic.internals.def-macro.clopen
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]]
   [schemallic.types.schema :refer [ClopenOpts]]))

(s/defn apply-clopen-flag :- MalliObject
  "Adds a :closed flag to a Malli :map schema based on :closed or :open metadata.
   
   - ^:closed -> {:closed true}
   - ^:open   -> {:closed false} (optional, open is default)
   - No metadata -> leaves the map as-is (no empty options map added)
  
   Leaves non-map schemas unchanged."
  [sch    :- MalliObject
   & opts :- [s/Any]]
  (let [{:keys [closed? open?]}
        (s/validate ClopenOpts (apply hash-map opts))]
    (if (and (vector? sch) (= (first sch) :map))
      (let [has-opts? (map? (second sch))
            sch-opts (if has-opts? (second sch) {})
            entries (if has-opts? (drop 2 sch) (drop 1 sch))
            clo-flag (cond
                       closed? true
                       open? false
                       :else nil)
            new-sch (if (some? clo-flag)
                      (into [:map (assoc sch-opts :closed clo-flag)] entries)
                      (if has-opts?
                        sch
                        (into [:map] entries)))]
        new-sch)
      sch)))

(s/defn maybe-apply-clopen :- MalliObject
  "Apply `apply-clopen-flag` if the Var has :closed metadata and the schema is a map."
  [vname :- s/Symbol
   sch   :- MalliObject]
  (if (and (:closed (meta vname))
           (vector? sch)
           (= (first sch) :map))
    (apply-clopen-flag sch :closed? true)
    sch))