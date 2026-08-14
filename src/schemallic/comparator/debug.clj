(ns ^:no-doc schemallic.comparator.debug
  "Debug-printing helpers for the comparator.

   Provides indented printing (make-debug-printer) and the shared
   mismatch-reporting convention (debug-mismatch) that every comparator
   namespace uses to log the first difference before returning false."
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
  "Logs mismatch via print-fn and returns false"
  [print-fn :- (s/=> s/Any s/Any)
   msg      :- s/Str
   & vs     :- [s/Any]]
  (apply print-fn msg vs)
  false)
