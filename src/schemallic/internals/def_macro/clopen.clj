(ns schemallic.internals.def-macro.clopen)

(defn apply-clopen-flag
  "Adds a :closed flag to a Malli :map schema based on :closed or :open metadata.
   - ^:closed -> {:closed true}
   - ^:open   -> {:closed false} (optional, open is default)
   - No metadata -> leaves the map as-is (no empty options map added)
   Leaves non-map schemas unchanged."
  [schema & {:keys [closed? open?]}]
  (if (and (vector? schema) (= (first schema) :map))
    (let [has-opts? (map? (second schema))
          opts (if has-opts? (second schema) {})
          entries (if has-opts? (drop 2 schema) (drop 1 schema))
          closed-flag (cond
                        closed? true
                        open? false
                        :else nil)
          new-schema (if (some? closed-flag)
                       (into [:map (assoc opts :closed closed-flag)] entries)
                       (if has-opts?
                         schema
                         (into [:map] entries)))]
      new-schema)
    schema))

(defn maybe-apply-clopen
  "Apply `apply-clopen-flag` if the Var has :closed metadata and the schema is a map."
  [var-name schema]
  (if (and (:closed (meta var-name))
           (vector? schema)
           (= (first schema) :map))
    (apply-clopen-flag schema :closed? true)
    schema))