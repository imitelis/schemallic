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
   [schemallic.types.schema :refer [SchemaObj]]))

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

(require '[schema.core :as s])
(require '[malli.core :as m])

(def mPositiveInt
  [:and int? pos?])

(def sPositiveInt (s/constrained s/Int pos? "must be positive"))

(schema->malli sPositiveInt)

(require '[schema.core :as s])

(def sPositiveInt (s/constrained s/Int pos? "must be positive"))

;; Check field access:
;; Check what fields are available
(keys sPositiveInt)
;; or
(.getFields (class sPositiveInt))
;; or
(bean sPositiveInt)
