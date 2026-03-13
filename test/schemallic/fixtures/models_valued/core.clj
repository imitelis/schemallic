(ns schemallic.fixtures.models-valued.core
  (:require
   [schemallic.fixtures.models-valued.invalid :as i]
   [schemallic.fixtures.models-valued.valid :as v]))

(def models-valued-sample
  (delay
    [;; Basic primitives
     ["BasStr" v/bas-str i/bas-str]
     ["BasInt" v/bas-int i/bas-int]
     ["PrimStr" v/prim-str i/prim-str]
     ["PrimInt" v/prim-int i/prim-int]
     ["PrimNum" v/prim-num i/prim-num]
     ["PrimBool" v/prim-bool i/prim-bool]

     ;; Primitives with docstrings
     ["DocStr"        v/doc-str        i/doc-str]
     ["DocInt"        v/doc-int        i/doc-int]

     ;; Primitives with metadata
     ["MetaStr"       v/meta-str       i/meta-str]
     ["MetaInt"       v/meta-int       i/meta-int]

     ;; Primitives with metadata + docstring
     ["MetaDocStr"    v/meta-doc-str   i/meta-doc-str]
     ["MetaDocInt"    v/meta-doc-int   i/meta-doc-int]

     ;; Referenced schemas
     ["PredUserProfile" v/pred-user-profile i/pred-user-profile]
     ["Employee" v/employee i/employee]
     ["Student" v/student i/student]

     ;; Closed schemas
     ["ClosedUser" v/closed-user i/closed-user]
     ["ClosedCompany" v/closed-company i/closed-company]
     ["ClosedConfig" v/closed-config i/closed-config]

     ;; Open schemas 
     ["OpenUser" v/open-user i/open-user]
     ["OpenProject" v/open-project i/open-project]
     ["OpenOrder" v/open-order i/open-order]]))
