(ns schemallic.fixtures.failures.core
  (:require
   [schemallic.fixtures.failures.schema :as f]))

(def failures-sample
  (delay
    [;; Failures schemas
     ["JavaColorVal" f/JavaColorVal]
     ["JavaFileVal" f/JavaFileVal]
     ["JavaThreadVal" f/JavaThreadVal]
     ["ISeqVal" f/ISeqVal]
     ["IMapVal" f/IMapVal]
     ["IVectorVal" f/IVectorVal]
     ["FunctionSchemaVal" f/FunctionSchemaVal]
     ["ComplexFunctionSchemaVal" f/ComplexFunctionSchemaVal]
     ["MixedTypeSetVal" f/MixedTypeSetVal]
     ["MixedVectorVal" f/MixedVectorVal]
     ["ComplexMixedVectorVal" f/ComplexMixedVectorVal]
     ["CustomSchemaVal" f/CustomSchemaVal]
     ["UnsupportedComboVal" f/UnsupportedComboVal]
     ["ProtocolSchemaVal" f/ProtocolSchemaVal]]))
