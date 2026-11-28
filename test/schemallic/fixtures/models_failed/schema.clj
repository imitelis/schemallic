(ns schemallic.fixtures.models-failed.schema
  (:require [schema.core :as s])
  (:import [clojure.lang IFn IPersistentMap IPersistentVector ISeq]
           [java.awt Color]
           [java.io File]
           [java.lang Thread]))

"Intentionally kept on schema.core: this file tests failure paths
 for schema types that are intentionally unsupported or invalid
 (Java types, protocol schemas, mixed collections, custom Schema
 instances, etc.). Migrating to schemallic.core would change failure
 semantics."

;; Failed basic
(def JavaColorVal Color)
(def JavaFileVal File)
(def JavaThreadVal Thread)
(def ISeqVal ISeq)
(def IMapVal IPersistentMap)
(def IVectorVal IPersistentVector)

;; Failed mixed
(def MixedTypeSetVal #{s/Bool s/Uuid s/Inst})
(def MixedVectorVal [s/Str "literal-string" s/Int 42])
(def MixedVectorValMore [s/Str 123 :keyword s/Bool "another-literal"])

;; Failed others
(def CustomSchemaVal (reify s/Schema
                       (spec [_this] 'custom-schema)
                       (explain [_this] "Custom schema explanation")))
(def ProtocolSchemaVal (s/protocol IFn))
