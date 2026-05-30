(ns schemallic.fixtures.models-performed.core
  (:require
   [schemallic.fixtures.models-performed.schema :as s]))

(def performed-sample
  (delay
    [;; Performed schemas
     ["SmallSchema" s/small-schema 10]
     ["MediumSchema" s/medium-schema 100]
     ["LargeSchema" s/large-schema 1000]]))
