(ns ^:no-doc schemallic.generator.hints
  "Top-level dispatcher that attaches gen-only properties (:gen/fmap,
   :gen/schema) to a base schema based on the given props, so
   malli.generator produces good data instead of relying on such-that.
   The properties never affect validation or error messages.

   Collection props (:sorted, :sorted-desc, :contains, :min-count,
   :max-count, :non-empty, :empty) are delegated to
   schemallic.generator.collection; numeric props (:max-digits,
   :decimal-places) to schemallic.generator.numeric. Bases with no
   applicable strategy are returned unchanged."
  (:require
   [schema.core :as s]
   [schemallic.generator.collection :refer [collection-hints]]
   [schemallic.generator.numeric :refer [numeric-hints]]
   [schemallic.props.malli :refer [numeric-types]]
   [schemallic.types.malli :refer [MObject]]))

(s/defn gen-hints :- MObject
  "Attach gen-only properties to a base schema for the given props.
   Returns base unchanged when no strategy applies. See ns docstring."
  [base :- MObject
   props :- {s/Keyword s/Any}]
  (let [coll-kind-fn (requiring-resolve 'schemallic.transforms.malli/coll->kind)
        kind (and (vector? base) (coll-kind-fn base))
        tag (if (vector? base) (first base) base)]
    (cond
      kind
      (collection-hints base props kind)

      (numeric-types tag)
      (numeric-hints base props tag)

      :else
      base)))
