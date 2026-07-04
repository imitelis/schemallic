(ns schemallic.pplay
  (:require
   [clojure.data :as data]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen :refer [generatable?
                                                      seed-preserved?]]
   [schemallic.operator.core :refer [malli-patch]]))

#_(s/def my-var "doc" :- 42 s/Int)

(s/defn my-fn :- s/Int
  ([x :- s/Int] x)
  ([x :- s/Int, y :- s/Int] (+ x y)))

(my-fn 5)

(my-fn 3 5)

(s/def HOli {:id s/Int :name s/Str})

