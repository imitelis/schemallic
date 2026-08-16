(ns ^:no-doc schemallic.internals.def-macro.meta
  "Def-macro metadata application: forward schema ^{} onto the Malli form.

   Filters metadata through map-props and injects it as :map properties,
   leaving var-level metadata (doc/author) out of the Malli schema."
  (:require
   [schema.core :as s]
   [schemallic.props.malli :refer [map-props]]
   [schemallic.types.malli :refer [MObject]]))

(s/defn apply-meta :- MObject
  "Apply recognized Malli properties from schema metadata onto a :map schema.

   Only keys in `map-props` are forwarded to the Malli form.
   Other metadata (e.g. :doc, :version, :author) remains on the var
   via alter-meta! in expand.clj — not injected into the Malli schema."
  [meta-map :- (s/maybe s/Any)
   schema :- MObject]

  (let [raw (dissoc meta-map :schemallic/entry-meta :doc :schemallic/original-form)
        props (cond-> (select-keys raw map-props)
                (:open raw) (as-> p (assoc (dissoc p :open) :closed false)))]
    (if-not (seq props)
      schema
      (if (and (vector? schema) (= :map (first schema)))
        (let [has-opts? (map? (second schema))
              sch-opts (if has-opts? (second schema) {})
              entries (if has-opts? (drop 2 schema) (drop 1 schema))]
          (into [:map (merge sch-opts props)] entries))
        schema))))
