(ns schemallic.fixtures.failing.schema
  (:require
   [schema.core :as s]))

(def JavaColorVal java.awt.Color)
(def JavaFileVal java.io.File)
(def JavaThreadVal java.lang.Thread)

;; not invalid, but complex to convert
#_(def ConstrainedIntVal
    (s/constrained s/Int #(and (> % 0) (< % 1000) (even? %))))

#_(def ConstrainedStringVal
    (s/constrained s/Str #(and (> (count %) 5) (.contains % "@"))))

(def ISeqVal clojure.lang.ISeq)
(def IMapVal clojure.lang.IPersistentMap)
(def IVectorVal clojure.lang.IPersistentVector)

(def FunctionSchemaVal
  (s/=> s/Int [s/Int s/Int]))

(def ComplexFunctionSchemaVal
  (s/=> {:result s/Str :count s/Int}
        [s/Str s/Int (s/optional s/Bool "debug")]))

(def MixedTypeSetVal #{s/Bool s/Uuid s/Inst})
(def MixedVectorVal [s/Str "literal-string" s/Int 42])
(def ComplexMixedVectorVal [s/Str 123 :keyword s/Bool "another-literal"])

(def CustomSchemaVal
  (reify s/Schema
    (spec [_] 'custom-schema)
    (explain [_] "Custom schema explanation")))

;; Additional problematic schemas
(def UnsupportedComboVal
  #_{:clj-kondo/ignore [:deprecated-var]}
  (s/both s/Str (s/pred #(> (count %) 10))))

(def ProtocolSchemaVal
  (s/protocol clojure.lang.IFn))