(ns schemallic.unit.internals.aux.def-macro.registry)

(defn reset-registry []
  (let [reg-var (ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry)]
    (when reg-var
      (reset! @reg-var {}))))
