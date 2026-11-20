(ns schemallic.integration.schemallic.aux.sandbox)

(defmacro with-temp-ns [& body]
  `(let [ns-sym# (gensym "schemallic-test-ns-")]
     (try
       (binding [*ns* (create-ns ns-sym#)]
         (clojure.core/refer 'clojure.core)

         (require
          '[schemallic.core :as s]
          '[schemallic.fixtures.models.schema :as c])

         ~@body)
       (finally
         (remove-ns ns-sym#)))))
