(ns schemallic.fixtures.models-constrained.core
  (:require
   [schemallic.fixtures.models-constrained.invalid :as i]
   [schemallic.fixtures.models-constrained.schema :as s]
   [schemallic.fixtures.models-constrained.valid :as v]))

(def models-constrained-sample
  (delay
    [;; Simple
     ["SimpleAge" s/SimpleAge v/simple-age i/simple-age]
     ["SimpleString" s/SimpleString v/simple-string i/simple-string]
     ["SimpleNumeric" s/SimpleNumeric v/simple-numeric i/simple-numeric]
     ["SimpleBounds" s/SimpleBounds v/simple-bounds i/simple-bounds]
     ["SimpleDigits" s/SimpleDigits v/simple-digits i/simple-digits]
     ["SimpleFormats" s/SimpleFormats v/simple-formats i/simple-formats]
     ["SimpleScores" s/SimpleScores v/simple-scores i/simple-scores]

     ;; Collection constraints (C25)
     ["CollectionMaps" s/CollectionMaps v/collection-maps i/collection-maps-invalid]

     ;; Medium
     ["MediumProduct" s/MediumProduct v/medium-product i/medium-product]
     ["MediumUser" s/MediumUser v/medium-user i/medium-user]
     ["MediumOrder" s/MediumOrder v/medium-order i/medium-order]
     ["MediumUniqueness" s/MediumUniqueness v/medium-uniqueness i/medium-uniqueness]
     ["MediumTupleConstraints" s/MediumTupleConstraints v/medium-tuple-constraints i/medium-tuple-constraints]
     ["MediumMapConstraints" s/MediumMapConstraints v/medium-map-constraints i/medium-map-constraints]

     ;; Complex
     ["ComplexUserProfile" s/ComplexUserProfile v/complex-user-profile i/complex-user-profile]
     ["ComplexGameCharacter" s/ComplexGameCharacter v/complex-game-character i/complex-game-character]
     ["ComplexOrder" s/ComplexOrder v/complex-order i/complex-order]]))
