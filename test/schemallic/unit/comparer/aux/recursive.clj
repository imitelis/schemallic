(ns schemallic.unit.comparer.aux.recursive)

(defn with-mock-equal
  [& {:keys [always-return] :or {always-return true}}]
  (let [calls (atom [])
        eq-fn (fn [a b depth]
                (swap! calls conj [a b depth])
                always-return)]
    [eq-fn calls]))