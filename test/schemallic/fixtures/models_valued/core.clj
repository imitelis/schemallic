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

     ;; Primitives docstrings
     ["DocStr" v/doc-str i/doc-str]
     ["DocInt" v/doc-int i/doc-int]

     ;; Primitives metadata
     ["MetaStr" v/meta-str i/meta-str]
     ["MetaInt" v/meta-int i/meta-int]

     ;; Primitives docstring and metadata
     ["DocMetaStr" v/doc-meta-str i/doc-meta-str]
     ["DocMetaInt" v/doc-meta-int i/doc-meta-int]

     ;; Referenced schemas
     ["PredUserProfile" v/pred-user-profile i/pred-user-profile]
     ["Student" v/student i/student]
     ["Employee" v/employee i/employee]

     ;; Referenced docstring
     ["DocPredUserProfile" v/doc-pred-user-profile i/doc-pred-user-profile]
     ["DocStudent" v/doc-student i/doc-student]
     ["DocEmployee" v/doc-employee i/doc-employee]

     ;; Referenced metadata
     ["MetaPredUserProfile" v/meta-pred-user-profile i/meta-pred-user-profile]
     ["MetaStudent" v/meta-student i/meta-student]
     ["MetaEmployee" v/meta-employee i/meta-employee]

     ;; Referenced doc+meta
     ["DocMetaPredUserProfile" v/doc-meta-pred-user-profile i/doc-meta-pred-user-profile]
     ["DocMetaStudent" v/doc-meta-student i/doc-meta-student]
     ["DocMetaEmployee" v/doc-meta-employee i/doc-meta-employee]

     ;; Closed schemas
     ["ClosedUser" v/closed-user i/closed-user]
     ["ClosedCompany" v/closed-company i/closed-company]
     ["ClosedConfig" v/closed-config i/closed-config]

     ;; Closed docstring
     ["DocClosedUser" v/doc-closed-user i/doc-closed-user]
     ["DocClosedCompany" v/doc-closed-company i/doc-closed-company]
     ["DocClosedConfig" v/doc-closed-config i/doc-closed-config]

     ;; Closed metadata
     ["MetaClosedUser" v/meta-closed-user i/meta-closed-user]
     ["MetaClosedCompany" v/meta-closed-company i/meta-closed-company]
     ["MetaClosedConfig" v/meta-closed-config i/meta-closed-config]

     ;; Closed doc+meta
     ["DocMetaClosedUser" v/doc-meta-closed-user i/doc-meta-closed-user]
     ["DocMetaClosedCompany" v/doc-meta-closed-company i/doc-meta-closed-company]
     ["DocMetaClosedConfig" v/doc-meta-closed-config i/doc-meta-closed-config]

     ;; Open schemas
     ["OpenUser" v/open-user i/open-user]
     ["OpenProject" v/open-project i/open-project]
     ["OpenOrder" v/open-order i/open-order]

     ;; Open docstring
     ["DocOpenUser" v/doc-open-user i/doc-open-user]
     ["DocOpenProject" v/doc-open-project i/doc-open-project]
     ["DocOpenOrder" v/doc-open-order i/doc-open-order]

     ;; Open metadata
     ["MetaOpenUser" v/meta-open-user i/meta-open-user]
     ["MetaOpenProject" v/meta-open-project i/meta-open-project]
     ["MetaOpenOrder" v/meta-open-order i/meta-open-order]

     ;; Open doc+meta
     ["DocMetaOpenUser" v/doc-meta-open-user i/doc-meta-open-user]
     ["DocMetaOpenProject" v/doc-meta-open-project i/doc-meta-open-project]
     ["DocMetaOpenOrder" v/doc-meta-open-order i/doc-meta-open-order]]))
