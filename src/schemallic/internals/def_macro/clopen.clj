(ns schemallic.internals.def-macro.clopen
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]]
   [schemallic.types.schema :refer [SchemaClopenOpts]]))

(s/defn apply-clopen-flag :- MalliObject
  "Adds a :closed flag to a Malli :map schema based on :closed or :open metadata.
   
   - ^:closed -> {:closed true}
   - ^:open   -> {:closed false} (optional, open is default)
   - No metadata -> leaves the map as-is (no empty options map added)
  
   Leaves non-map schemas unchanged."
  [schema :- MalliObject
   & opts :- [s/Any]]
  (let [{:keys [closed? open?]}
        (s/validate SchemaClopenOpts (apply hash-map opts))]
    (if (and (vector? schema) (= (first schema) :map))
      (let [has-opts? (map? (second schema))
            opts-map (if has-opts? (second schema) {})
            entries (if has-opts? (drop 2 schema) (drop 1 schema))
            closed-flag (cond
                          closed? true
                          open? false
                          :else nil)
            new-schema (if (some? closed-flag)
                         (into [:map (assoc opts-map :closed closed-flag)] entries)
                         (if has-opts?
                           schema
                           (into [:map] entries)))]
        new-schema)
      schema)))

(s/defn maybe-apply-clopen :- MalliObject
  "Apply `apply-clopen-flag` if the Var has :closed metadata and the schema is a map."
  [var-name :- s/Symbol
   schema :- MalliObject]
  (if (and (:closed (meta var-name))
           (vector? schema)
           (= (first schema) :map))
    (apply-clopen-flag schema :closed? true)
    schema))