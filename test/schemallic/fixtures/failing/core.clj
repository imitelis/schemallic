(ns schemallic.fixtures.failing.core
  (:require
   [schemallic.fixtures.failing.schema :as f]))

(def failing-sample
  [["JavaColorVal" f/JavaColorVal]
   ["JavaFileVal" f/JavaFileVal]
   ["JavaThreadVal" f/JavaThreadVal]
   ;; ["ConstrainedIntVal" f/ConstrainedIntVal]
   ;; ["ConstrainedStringVal" f/ConstrainedStringVal]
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
   ["ProtocolSchemaVal" f/ProtocolSchemaVal]])
