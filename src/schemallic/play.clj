(ns schemallic.play 
  (:require
    [schemallic.core :as s] 
   [schemallic.gen :as g]))

(s/def User {:id ^{:min 0} s/Int
           :name s/Str
           :email (s/maybe s/Str)
           :roles [s/Keyword]})

;; (def name :- schema value)

(s/def my-user :- User {:id 1
                 :name 0
                 :email nil
                 :roles [:admin :user]})

;; (def ^{:doc {:any :map}} name :- schema value)

(s/def other-user :- User {:id -1
                        :name 0
                        :email nil
                        :roles [:admin :user]})

(g/gen-schema 2 4)

(g/gen-data User {:name "David"})
