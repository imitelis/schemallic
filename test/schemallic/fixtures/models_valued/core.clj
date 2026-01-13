(ns schemallic.fixtures.models-valued.core
  (:require
   [schemallic.fixtures.models-valued.invalid :as i]
   [schemallic.fixtures.models-valued.valid :as v]))

(def models-valued-sample
  (delay
    [;; Basic primitives
     ["BasStr" #'v/bas-str i/bas-str]
     ["BasInt" #'v/bas-int i/bas-int]
     ["PrimStr" #'v/prim-str i/prim-str]
     ["PrimInt" #'v/prim-int i/prim-int]
     ["PrimNum" #'v/prim-num i/prim-num]
     ["PrimBool" #'v/prim-bool i/prim-bool]

     ;; Referenced schemas
     ["PredUserProfile" #'v/pred-user-profile i/pred-user-profile]
     ["Employee" #'v/employee i/employee]
     ["GameCharacter" #'v/game-character i/game-character]

     ;; Closed schemas
     ["ClosedUser" #'v/closed-user i/closed-user]
     ["ClosedCompany" #'v/closed-company i/closed-company]
     ["ClosedConfig" #'v/closed-config i/closed-config]

     ;; Open schemas 
     ["OpenUser" #'v/open-user i/open-user]
     ["OpenProject" #'v/open-project i/open-project]
     ["OpenOrder" #'v/open-order i/open-order]]))