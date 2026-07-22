(ns schemallic.integration.schemallic.aux.malli
  (:require
   [clojure.walk :as walk]
   [schemallic.props.malli :refer [map-props]])
  (:import [java.util.regex Pattern]))

(defn sanitize [form]
  (->> form
       (walk/postwalk
        (fn [x]
          (cond
            (fn? x) :fn
            (instance? Pattern x) [:re (str x)]
            (and (map? x)
                 (= x (select-keys x [:line :column])))
            nil
            (and (map? x)
                 (some map-props (keys x)))
            (select-keys x map-props)
            (and (vector? x)
                 (#{:enum} (first x)))
            (into [(first x)] (sort (rest x)))
            :else x)))
       (walk/postwalk
        (fn [x]
          (if (and (vector? x)
                   (> (count x) 2)
                   (nil? (second x)))
            (into [(first x)] (drop 2 x))
            x)))))

(defn contains-strings?
  [x]
  (cond
    (string? x) true
    (map? x)    (some contains-strings? (vals x))
    (coll? x)   (some contains-strings? x)
    :else       false))
