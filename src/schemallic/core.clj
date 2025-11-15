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
   [schemallic.converter.core :refer [schema->malli*]]
   [schemallic.types.malli :refer [MalliObj MalliTypes]]
   [schemallic.types.schema :refer [SchemaObj]]))

(s/defn schema->malli :- MalliObj
  [schema :- SchemaObj]
  (let [malli (schema->malli* schema)]
    ;; Wrap top-level bare types in vector
    (if (or (keyword? malli)
            (symbol? malli)
            (MalliTypes malli))
      [malli]
      malli)))