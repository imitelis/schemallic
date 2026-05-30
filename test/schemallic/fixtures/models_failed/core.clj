(ns schemallic.fixtures.models-failed.core
  (:require
   [schemallic.fixtures.models-failed.schema :as f]))

(def failed-sample
  (delay
    [;; Failed schemas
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
