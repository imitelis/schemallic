(ns schemallic.fixtures.performance.core
  (:require
   [schemallic.fixtures.performance.schema :as s]))

(def performance-sample
  (delay
    [;; Performance schemas
     ["SmallSchema" s/small-schema 10]
     ["MediumSchema" s/medium-schema 100]
     ["LargeSchema" s/large-schema 1000]]))
