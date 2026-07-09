(ns schemallic.internals.def-macro.meta
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn apply-meta :- MObject
  "Apply arbitrary metadata as Malli properties on a :map schema."
  [m :- (s/maybe s/Any)
   s :- MObject]
  ;; resolve-schema uses postwalk which strips map metadata, so after
  ;; store-schema the Malli form has no ^{} properties. We re-apply them here.
  (if-not (and (map? m) (seq (dissoc m :schemallic/entry-meta)))
    s
    (if (and (vector? s) (= :map (first s)))
      (let [props (cond-> (dissoc m :schemallic/entry-meta)
                    ;; :open is syntactic sugar for :closed false
                    (:open m) #_{:clj-kondo/ignore [:type-mismatch]}
                    (assoc (dissoc :open) :closed false))
            has-opts? (map? (second s))
            sch-opts (if has-opts? (second s) {})
            flds (if has-opts? (drop 2 s) (drop 1 s))]
        (into [:map (merge sch-opts props)] flds))
      s)))
