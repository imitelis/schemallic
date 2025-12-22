(ns schemallic.helpers.schema-meta)

(defn attach-meta
  "Attach metadata from the original schema value to the result.
   Also optionally merge it into the Var metadata."
  [var-name schema-val result]
  (let [meta-map (meta schema-val)
        result-with-meta (if meta-map
                           (with-meta result meta-map)
                           result)]
    (when meta-map
      (alter-meta! var-name merge meta-map))
    result-with-meta))