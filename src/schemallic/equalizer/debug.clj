(ns schemallic.equalizer.debug
  (:require
   [clojure.string :refer [join]]))

(defn make-debug-printer
  "Creates a debug printer function with proper indentation for given depth"
  [depth]
  (let [indent (join (repeat depth "  "))]
    (fn [& args] (apply println indent args))))

(defn debug-mismatch
  "Prints debug message for mismatched values and returns false"
  [print-fn message & values]
  (apply print-fn message values)
  false)