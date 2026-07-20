(ns schemallic.fixtures.models-failed.schema
  (:require [schema.core :as s])
  (:import [clojure.lang IFn IPersistentMap IPersistentVector ISeq]
           [java.awt Color]
           [java.io File]
           [java.lang Thread]))

"Intentionally kept on schema.core: this file tests failure paths
 for schema types that are intentionally unsupported or invalid
 (Java types, protocols, complex fn schemas, mixed types, etc.).
 Migrating to schemallic.core would change failure semantics."

;; Failed schemas
(def JavaColorVal Color)
(def JavaFileVal File)
(def JavaThreadVal Thread)
(def ISeqVal ISeq)
(def IMapVal IPersistentMap)
(def IVectorVal IPersistentVector)

(def FunctionSchemaVal (s/=> s/Int [s/Int s/Int]))
(def ComplexFunctionSchemaVal (s/=> {:result s/Str :count s/Int}
                                    [s/Str s/Int (s/optional s/Bool "debug")]))
(def MixedTypeSetVal #{s/Bool s/Uuid s/Inst})

(def MixedVectorVal [s/Str "literal-string" s/Int 42])
(def ComplexMixedVectorVal [s/Str 123 :keyword s/Bool "another-literal"])
(def CustomSchemaVal (reify s/Schema
                       (spec [_this] 'custom-schema)
                       (explain [_this] "Custom schema explanation")))

#_{:clj-kondo/ignore [:deprecated-var]}
(def UnsupportedComboVal (s/both s/Str (s/pred #(> (count %) 10))))
(def ProtocolSchemaVal (s/protocol IFn))
