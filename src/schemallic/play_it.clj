(ns schemallic.play-it 
  (:require
   [schemallic.core :as s]))

(s/explain
 {:a s/Int}
 {:a 42})
;; => nil

(s/explain
 {:a s/Int}
 {:a "nope"})
