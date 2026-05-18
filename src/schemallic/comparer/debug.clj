(ns schemallic.comparer.debug
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s]
   [schemallic.types.malli :refer [MDebugFn]]))

(s/defn make-debug-printer :- MDebugFn
  "Creates a debug printer function with proper indentation for given depth"
  [depth :- s/Int]
  (let [indent (join (repeat depth "  "))]
    (fn [& args] (apply println indent args))))

(s/defn debug-mismatch :- s/Bool
  "Prints debug message for mismatched values and returns false"
  [print-fn :- (s/=> s/Any s/Any)
   msg      :- s/Str
   & vs     :- [s/Any]]
  (apply print-fn msg vs)
  false)
