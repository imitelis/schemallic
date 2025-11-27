;; Copyright (c) David Saavedra (imitelis). All rights reserved.
;; The use and distribution terms for this software are covered by the
;; Eclipse Public License 1.0 (https://opensource.org/license/epl-1-0/)
;; which can be found in the file LICENSE at the root of this distribution.
;; By using this software in any fashion, you are agreeing to be bound by
;; the terms of this license.
;; You must not remove this notice, or any other, from this software.

(ns schemallic.core
  (:require
   [schema.core :as s]
   [schemallic.converter.core :refer [s->m]]
   [schemallic.types.malli :refer [MalliObj]]
   [schemallic.types.schema :refer [SchemaObj]]
   [schemallic.utils.core :refer [malli=]]))

(s/defn schema->malli :- MalliObj
  [s :- SchemaObj]
  "Converts a Schema object to its equivalent Malli schema representation
   Wraps bare types in vectors and provides detailed error information on failure"
  (try
    (let [m (s->m s)]
      ;; Wrap top-level bare types in vector
      (if (and (keyword? m)           ; Only bare keywords
               (not (vector? m))      ; Don't wrap vectors 
               (not (map? m)))
        [m]
        m))
    (catch Exception e
      (throw (ex-info "Schema conversion failed"
                      {:schema s :error (.getMessage e)}
                      e)))))

(def ConstPositiveInt
  (s/pred pos?))

(def M-ConstPositiveInt
  [:fn pos?])

(= (schema->malli ConstPositiveInt) M-ConstPositiveInt)

(def ConstUser
  {:age (s/pred pos?)
   :score (s/pred #(<= % 100))})

(def M-ConstUser
  [:map
   [:age [:fn pos?]]
   [:score [:fn #(<= % 100)]]])

(malli= (schema->malli ConstUser) M-ConstUser)
;; => true

(def ConstUserScores
  (s/constrained
   {:age (s/pred pos?)
    :scores [(s/pred pos?)]}
   #(> (count (:scores %)) 0)))

(def M-ConstUserScores
  [:and
   [:map {:closed true}
    [:age [:fn pos?]]
    [:scores [:vector [:fn pos?]]]]
   [:fn #(> (count (:scores %)) 0)]])

(malli= (schema->malli ConstUserScores) M-ConstUserScores)
;; => true
