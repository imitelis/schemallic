(ns schemallic.main-play
  (:require
   [clojure.test.check.generators :as tcg]
   [malli.generator :as mg]
   [schemallic.core :as s]
   [schemallic.fixtures.models.schema :as c]))

#_(s/def Shape
    "asadasd"
    (with-meta
      {:type s/Str
       :coordinates [s/Int]}
      {:doc "DSUUF"}))

#_(Shape)
#_(meta Shape)

#_(s/form Shape)

#_(s/def starting-shape :- Shape
    {:type "123"
     :coordinates [23.1 45]})

#_(s/def ^:closed Employer
    {:name s/Str
     :industry {:age s/Int
                :size s/Int
                :info {:name s/Str}}
     :size s/Int
     :shape Shape})

#_(println "Malli form:" (s/form Employer))

#_(s/def an-employer :- Employer
    {:name "Initech"
     :industry {:age 12
                :size 12
                :info {:name "hey"
                       :age 12}}
     :size 5000
     :shape :nope})

#_((def gen (mg/generator c/GameCharacter))
   (def valid-char (tcg/generate gen))

   (s/validate c/GameCharacter valid-char))