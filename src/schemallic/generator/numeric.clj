(ns ^:no-doc schemallic.generator.numeric
  "Generation strategies for numeric type props, attached to the base schema as
   gen-only properties (:gen/fmap, :gen/schema) so malli.generator produces
   good data instead of relying on such-that. The properties never affect
   validation or error messages.

   Numeric props (:max-digits, :decimal-places) get a magnitude-bounded
   :gen/schema or a rounding :gen/fmap — malli's :int/:double generators
   produce very large or high-precision values that would exhaust such-that
   retries otherwise."
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn round-fmap :- (s/pred fn?)
  "Returns a :gen/fmap fn that rounds generated values to n decimal places."
  [n :- s/Int]
  (let [p (Math/pow 10 n)]
    (fn [x] (/ (Math/round (* x p)) p))))

(s/defn numeric-hints :- MObject
  "Attach gen-only properties to a numeric base schema for :max-digits and
   :decimal-places so malli.generator produces passing data on the first try.
   - :max-digits n  -> bound magnitude to 10^n - 1 via :gen/schema
   - :decimal-places n -> round generated values to n places via :gen/fmap
     (ints/longs have zero decimal places and need no hint)"
  [base :- MObject
   props :- {s/Keyword s/Any}
   tag :- s/Keyword]
  ;; requiring-resolve: transforms.props requires generator.hints, which
  ;; requires this ns; a direct require here would form a compile-time cycle.
  (let [with-props-fn (requiring-resolve 'schemallic.transforms.props/with-props)
        max-digits (when-let [n (:max-digits props)]
                     (dec (long (Math/pow 10 n))))
        gen-props (cond-> {}
                    max-digits
                    (assoc :gen/schema
                           (if (vector? base)
                             (with-props-fn base {:min (- max-digits) :max max-digits})
                             [tag {:min (- max-digits) :max max-digits}]))

                    (and (:decimal-places props) (not (contains? #{:int :long} tag)))
                    (assoc :gen/fmap (round-fmap (:decimal-places props))))]
    (if (seq gen-props)
      (if (vector? base)
        (with-props-fn base gen-props)
        [tag gen-props])
      base)))
