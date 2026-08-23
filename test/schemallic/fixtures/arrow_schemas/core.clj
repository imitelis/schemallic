(ns schemallic.fixtures.arrow-schemas.core
  (:require [schemallic.fixtures.arrow-schemas.invalid :as i]
            [schemallic.fixtures.arrow-schemas.schema :as sch]
            [schemallic.fixtures.arrow-schemas.valid :as v]))

(def arrow-fixtures
  (delay
    [;; Single-arity schemas
     ;; [label schema-form valid-fn valid-input expected-output invalid-non-fn]
     ["Int->Str"       (sch/single-arity-forms :int->str)       (v/arrow-fns :int->str)       (v/arrow-inputs :int->str)       (v/arrow-outputs :int->str)       (i/non-functions :int->str)]
     ["Str+Int->Bool"  (sch/single-arity-forms :str+int->bool)  (v/arrow-fns :str+int->bool)  (v/arrow-inputs :str+int->bool)  (v/arrow-outputs :str+int->bool)  (i/non-functions :str+int->bool)]
     ["Str->Str"       (sch/single-arity-forms :str->str)       (v/arrow-fns :str->str)       (v/arrow-inputs :str->str)       (v/arrow-outputs :str->str)       (i/non-functions :str->str)]
     ["Int+Int->Int"   (sch/single-arity-forms :int+int->int)   (v/arrow-fns :int+int->int)   (v/arrow-inputs :int+int->int)   (v/arrow-outputs :int+int->int)   (i/non-functions :int+int->int)]
     ["Bool->Keyword"  (sch/single-arity-forms :bool->keyword)  (v/arrow-fns :bool->keyword)  (v/arrow-inputs :bool->keyword)  (v/arrow-outputs :bool->keyword)  (i/non-functions :bool->keyword)]

     ;; Multi-arity schemas (no input/output validation, just schema form)
     ;; [label schema-form nil nil nil nil]
     ["MultiStrStr"    (sch/multi-arity-forms :multi-str-str)   nil nil nil nil]
     ["MultiIntInt"    (sch/multi-arity-forms :multi-int-int)   nil nil nil nil]]))