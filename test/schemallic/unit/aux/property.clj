(ns schemallic.unit.aux.property
  (:require
   [clojure.test.check.clojure-test :as ct]))

(defn silent-fixture
  [f]
  (binding [ct/*report-completion* false]
    (f)))

(defn silent-out-fixture
  [f]
  (binding [ct/*report-completion* false
            *out* (java.io.StringWriter.)]
    (f)))
