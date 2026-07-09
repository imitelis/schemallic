(ns schemallic.unit.comparator.aux.core
  (:require
   [clojure.test :refer [is]]))

(def debug-fn (fn [& _args] nil))

(defn ok? [expr] (is (true? expr)))

(defn not-ok? [expr] (is (false? expr)))
