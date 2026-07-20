(ns schemallic.integration.schemallic.aux.malli
  (:require
   [clojure.walk :as walk])
  (:import [java.util.regex Pattern]))

(def ^:private malli-standard-props
  "Malli recognized :map properties — everything else is schema-level metadata
   that apply-meta may inject but hand-written Malli forms don't include."
  #{:closed :optional :title :description :group})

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
                 (some malli-standard-props (keys x)))
            (select-keys x malli-standard-props)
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
