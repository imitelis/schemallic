(ns schemallic.internals.def-macro.meta
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(def ^:private malli-map-props
  "Keys that Malli recognizes as :map schema properties.
   Other metadata (e.g. :doc, :version, :author) stays on the var only."
  #{:closed :open :optional :title :description :group})

(s/defn apply-meta :- MObject
  "Apply recognized Malli properties from schema metadata onto a :map schema.

   Only keys in `malli-map-props` are forwarded to the Malli form.
   Other metadata (e.g. :doc, :version, :author) remains on the var
   via alter-meta! in expand.clj — not injected into the Malli schema."
  [m :- (s/maybe s/Any)
   s :- MObject]

  (let [raw (dissoc m :schemallic/entry-meta :doc)
        props (cond-> (select-keys raw malli-map-props)
                (:open raw) (as-> p (assoc (dissoc p :open) :closed false)))]
    (if-not (seq props)
      s
      (if (and (vector? s) (= :map (first s)))
        (let [has-opts? (map? (second s))
              sch-opts (if has-opts? (second s) {})
              flds (if has-opts? (drop 2 s) (drop 1 s))]
          (into [:map (merge sch-opts props)] flds))
        s))))
