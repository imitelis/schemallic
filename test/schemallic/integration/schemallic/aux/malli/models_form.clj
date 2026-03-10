(ns schemallic.integration.schemallic.aux.malli.models-form
  (:require
   [clojure.walk :as walk])
  (:import [java.util.regex Pattern]))

(defn sanitize [form]
  (walk/postwalk
   (fn [x]
     (cond
       (fn? x) :fn
       (instance? Pattern x) [:re (str x)]
       (and (vector? x)
            (#{:enum} (first x)))
       (into [(first x)] (sort (rest x)))
       :else x))
   form))
