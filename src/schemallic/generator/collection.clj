(ns ^:no-doc schemallic.generator.collection
  "Generation strategies for collection type props, attached to the base schema
   as gen-only properties (:gen/fmap, :gen/schema) so malli.generator produces
   good data instead of relying on such-that. The properties never affect
   validation or error messages.

   Collection props (:sorted, :sorted-desc, :contains, :min-count,
   :max-count, :non-empty, :empty) get ordering/presence :gen/fmap or a
   size-constrained :gen/schema. Dispatched from schemallic.generator.hints."
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MCollKind MObject]]))

(s/defn sort-fmap :- (s/pred fn?)
  "Returns a transformation fn for :gen/fmap that reorders generated data
   according to the collection kind:
   - :set  -> a sorted-set, or a descending sorted-set-by when desc?
   - :map  -> a sorted-map, or a descending sorted-map-by when desc?
   - :vec/:tuple -> a sorted vector
   Sorting makes the :sorted/:sorted-desc [:fn] constraint pass on first
   generation instead of relying on such-that retries."
  [desc? :- s/Bool
   kind :- MCollKind]
  (case kind
    :set
    (fn [coll]
      (if desc?
        (into (sorted-set-by #(compare %2 %1)) coll)
        (into (sorted-set) coll)))
    :map
    (fn [m]
      (if desc?
        (into (sorted-map-by #(compare %2 %1)) m)
        (into (sorted-map) m)))
    (fn [coll]
      (vec (if desc?
             (sort #(compare %2 %1) coll)
             (sort compare coll))))))

(s/defn contains-fmap :- (s/pred fn?)
  "Returns a transformation fn for :gen/fmap that guarantees the value x is
   present in the generated collection: appends x when missing and is a no-op
   when already present. Idempotent for sets (conj of an existing member)."
  [x :- s/Any]
  (fn [coll]
    (if (some #(= % x) coll)
      coll
      (conj coll x))))

(s/defn collection-size-bounds :- [s/Any]
  "Return [min max] generation bounds from collection count props."
  [props :- {s/Keyword s/Any}]
  [(or (:min-count props) (when (:non-empty props) 1))
   (or (:max-count props) (when (:empty props) 0))])

(s/defn collection-hints :- MObject
  "Attach gen-only properties to a collection base schema for the given props.
   Returns base unchanged when no strategy applies. See ns docstring."
  [base :- MObject
   props :- {s/Keyword s/Any}
   kind :- MCollKind]
  ;; requiring-resolve: transforms.props requires generator.hints, which
  ;; requires this ns; a direct require here would form a compile-time cycle.
  (let [with-props-fn (requiring-resolve 'schemallic.transforms.props/with-props)
        fmap-fns
        (cond-> []
          (and (:sorted props) (contains? #{:vec :set :map :tuple} kind))
          (conj (sort-fmap false kind))

          (and (:sorted-desc props) (contains? #{:vec :set :map :tuple} kind))
          (conj (sort-fmap true kind))

          (and (:contains props) (contains? #{:vec :set} kind))
          (conj (contains-fmap (:contains props))))

        fmap (when (seq fmap-fns) (apply comp fmap-fns))
        [min-val max-val] (collection-size-bounds props)
        gen-props (cond-> {}
                    (and (= :vec kind) (or min-val max-val))
                    (assoc :gen/schema
                           (with-props-fn base
                             (cond-> {}
                               min-val (assoc :min min-val)
                               max-val (assoc :max max-val))))

                    fmap (assoc :gen/fmap fmap))]
    (if (seq gen-props)
      (with-props-fn base gen-props)
      base)))
