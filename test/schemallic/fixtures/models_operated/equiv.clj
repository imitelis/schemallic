(ns schemallic.fixtures.models-operated.equiv
  (:require
   [schemallic.core :as s]))

(s/def OpsUser {:id s/Int :name s/Str :email s/Str})

(def equiv-sample
  (delay
    [["same schema is equiv to itself"
      OpsUser OpsUser
      true]

     ["target has extra fields - still equiv"
      {:id s/Int :name s/Str}
      {:id s/Int :name s/Str :age s/Int :email s/Str}
      true]

     ["target missing fields - shared keys match, still equiv"
      {:id s/Int :name s/Str :email s/Str}
      {:id s/Int :name s/Str}
      true]

     ["type mismatch on shared key - not equiv"
      {:id s/Int :name s/Str}
      {:id s/Str :name s/Str}
      false]

     ["nested - source fields present in target"
      {:user {:id s/Int :name s/Str}}
      {:user {:id s/Int :name s/Str :email s/Str} :meta s/Bool}
      true]

     ["nested - shared nested keys match"
      {:user {:id s/Int :name s/Str :email s/Str}}
      {:user {:id s/Int :name s/Str}}
      true]

     ["empty source is equiv to anything"
      {}
      {:id s/Int :name s/Str}
      true]

     ["same predicate - equiv"
      {:n (s/pred pos?)}
      {:n (s/pred pos?)}
      true]

     ["different predicate on shared key - not equiv"
      {:n (s/pred pos?)}
      {:n (s/pred neg?)}
      false]]))
