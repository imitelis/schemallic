(ns schemallic.fixtures.models-failed.core
  (:require
   [schemallic.fixtures.models-failed.schema :as f]))

(def failed-sample
  (delay
    [;; Failed basic
     ["JavaColorVal" f/JavaColorVal]
     ["JavaFileVal" f/JavaFileVal]
     ["JavaThreadVal" f/JavaThreadVal]
     ["ISeqVal" f/ISeqVal]
     ["IMapVal" f/IMapVal]
     ["IVectorVal" f/IVectorVal]
     
     ;; Failed mixed
     ["MixedTypeSetVal" f/MixedTypeSetVal]
     ["MixedVectorVal" f/MixedVectorVal]
     ["MixedVectorValMore" f/MixedVectorValMore]
     
     ;; Failed others
     ["CustomSchemaVal" f/CustomSchemaVal]
     ["ProtocolSchemaVal" f/ProtocolSchemaVal]
     
     ;; N/A [fail]: supported vocabulary — adding it would remove failure semantics
     ]))
