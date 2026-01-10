(ns schemallic.main-play
  (:require
   [schemallic.core :as s]))


#_(s/def User :- s/Str "not-an-int")
   
(s/def Shape (with-meta
                  {:type s/Str
                   :coordinates [s/Int]}
                  {:doc "DSUUF"}))
  
   
(meta Shape)
   
(s/form Shape)
   
(s/def starting-shape :- Shape
  {:type "123"
   :coordinates [23.1 45]})

 #_   
   (s/def ^:closed Employer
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