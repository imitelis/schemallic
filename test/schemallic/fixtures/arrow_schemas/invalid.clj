(ns schemallic.fixtures.arrow-schemas.invalid)

;; Non-function values that should be rejected by function schemas
(def non-functions
  {:int->str       "not-a-fn"
   :str+int->bool  42
   :str->str       "not-a-fn"
   :int+int->int   "not-a-fn"
   :bool->keyword  123})