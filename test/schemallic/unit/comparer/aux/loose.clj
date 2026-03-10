(ns schemallic.unit.comparer.aux.loose
  (:require
   [clojure.test :refer [is]]
   [schemallic.unit.comparer.aux.core :refer [debug-fn]]))

(defn make-debug-mock []
  (let [calls (atom [])
        dbg (fn [& args] (swap! calls conj args))]
    {:dbg dbg :calls calls}))

(defn check-equal [f a b expected & [dbg]]
  (is (= expected (f a b (or dbg debug-fn)))))
