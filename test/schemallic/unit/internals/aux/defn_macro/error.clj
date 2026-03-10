(ns schemallic.unit.internals.aux.defn-macro.error
  (:require
   [clojure.test :refer [is]])
  (:import
   [clojure.lang ExceptionInfo]))

(defn throws-msg? [pattern f]
  (is (thrown-with-msg? ExceptionInfo pattern (f))))
