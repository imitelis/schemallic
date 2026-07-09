(ns schemallic.unit.comparator.aux.recursive
  (:require
   [clojure.test :refer [is]]
   [schemallic.unit.comparator.aux.core :refer [debug-fn]]))

(defn make-debug-mock []
  (let [calls (atom [])
        debug (fn [& args] (swap! calls conj args))
        mock-equal (constantly false)]
    {:debug debug :mock-equal mock-equal :calls calls}))

(defn with-mock-equal
  [& {:keys [always-return] :or {always-return true}}]
  (let [calls (atom [])
        eq-fn (fn [a b depth]
                (swap! calls conj [a b depth])
                always-return)]
    [eq-fn calls]))

(defn check-equal [f a b expected & [depth]]
  (let [[mock-equal _calls] (with-mock-equal :always-return expected)
        depth (or depth 0)]
    (is (= expected (f a b depth debug-fn mock-equal)))))
