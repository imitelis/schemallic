(ns schemallic.unit.comparer.aux.core
  (:require
   [clojure.test :refer [is]]))

(def debug-fn (fn [& _] nil))

(defn ok? [expr] (is (true? expr)))

(defn not-ok? [expr] (is (false? expr)))
