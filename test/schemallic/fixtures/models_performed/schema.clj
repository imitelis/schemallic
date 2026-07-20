(ns schemallic.fixtures.models-performed.schema
  (:require
   [schemallic.core :as s]))

;; Performed schemas
(def small-schema
  {:id (s/pred int?)
   :username (s/pred string?)
   :active (s/pred boolean?)
   :roles [(s/pred keyword?)]})

(def medium-schema
  (into {}
        (map (fn [i]
               [(keyword (str "key" i))
                {:value (s/pred int?)
                 :meta {:tags {s/Keyword s/Str}
                        :optional (s/maybe s/Str)}}])
             (range 100))))

(def large-schema
  (into {}
        (map (fn [i]
               [(keyword (str "item" i))
                {:id (s/pred int?)
                 :name (s/pred string?)
                 :settings {:theme (s/pred #{:dark :light})
                            :notifications (s/pred boolean?)}
                 :history [{:date s/Inst
                            :event s/Str}]
                 :callback (s/pred fn?)
                 :tags {s/Keyword s/Str}
                 :optional (s/maybe s/Str)
                 :pattern (s/pred #(re-matches #"\d{4}-\d{2}-\d{2}" %))
                 :fixed-value (s/pred #(= % 42))}])
             (range 1000))))
