(ns schemallic.unit.comparator.aux.loose
  (:require
   [clojure.test :refer [is]]
   [schemallic.unit.comparator.aux.core :refer [debug-fn]]))

(defn make-debug-mock []
  (let [calls (atom [])
        debug (fn [& args] (swap! calls conj args))]
    {:debug debug :calls calls}))

(defn check-equal [f a b expected & [debug]]
  (is (= expected (f a b (or debug debug-fn)))))
