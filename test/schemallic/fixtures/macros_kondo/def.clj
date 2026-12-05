(ns schemallic.fixtures.macros-kondo.def
  (:require
   [schemallic.core :as s]))

;; s/def docstrings and type annotations
(s/def username :- s/Str
  "john")

(s/def config "A config" :- {:port s/Int}
  {:port 3000})
