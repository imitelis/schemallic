(ns ^:no-doc schemallic.internals.fn-schema.parse
  "=>-macro argument parsing: classify single vs multi arity.

   Normalizes each arity's return type and argument types into the
   FnSchemaArgs map consumed by fn-schema.build."
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [FnSchemaArgs]]))

(s/defn parse-fn-schema-args :- FnSchemaArgs
  "Classify and normalize the raw arg list of the schemallic => macro.

   Handles both shapes:
   - (=> ReturnType ArgType1 ArgType2 ...)       ; single arity
   - (=> (=> Ret1 A1 ...) (=> Ret2 B1 ...) ...)  ; multi-arity

   Returns one map with a :kind discriminator (:single-arity or :multi-arity)
   and normalized :arities, each carrying a :return-type and its :arg-types."
  [args :- [s/Any]]
  (if (and (seq args)
           (list? (first args))
           (= '=> (ffirst args)))
    ;; Multi-arity: (=> ...) (=> ...) ...
    {:kind    :multi-arity
     :arities (mapv (fn [arity-form]
                      (let [[_ ret & fargs] arity-form]
                        {:return-type ret
                         :arg-types   fargs}))
                    args)}
    ;; Single arity: ReturnType Arg1 Arg2 ...
    {:kind    :single-arity
     :arities [{:return-type (first args)
                :arg-types   (rest args)}]}))
