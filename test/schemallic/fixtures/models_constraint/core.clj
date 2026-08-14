(ns schemallic.fixtures.models-constraint.core
  (:require
   [schemallic.fixtures.models-constraint.invalid :as i]
   [schemallic.fixtures.models-constraint.schema :as s]
   [schemallic.fixtures.models-constraint.valid :as v]))

(def models-constraint-sample
  (delay
    [;; Simple
     ["SimpleAge" s/SimpleAge v/simple-age i/simple-age]
     ["SimpleString" s/SimpleString v/simple-string i/simple-string]
     ["SimpleNumeric" s/SimpleNumeric v/simple-numeric i/simple-numeric]

     ;; Medium
     ["MediumProduct" s/MediumProduct v/medium-product i/medium-product]
     ["MediumUser" s/MediumUser v/medium-user i/medium-user]
     ["MediumOrder" s/MediumOrder v/medium-order i/medium-order]
     ["SimpleScores" s/SimpleScores v/simple-scores i/simple-scores]
     ["CollectionMaps" s/CollectionMaps v/collection-maps i/collection-maps-invalid]

     ;; Complex
     ["ComplexUserProfile" s/ComplexUserProfile v/complex-user-profile i/complex-user-profile]
     ["ComplexGameCharacter" s/ComplexGameCharacter v/complex-game-character i/complex-game-character]
     ["ComplexOrder" s/ComplexOrder v/complex-order i/complex-order]]))
