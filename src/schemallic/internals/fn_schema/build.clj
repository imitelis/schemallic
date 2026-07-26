(ns ^:no-doc schemallic.internals.fn-schema.build
  "Schema form construction: build [:-> ...] and [:function ...] Malli schemas."
  (:require
   [clojure.walk :as walk]
   [schemallic.internals.fn-schema.resolve :as resolve]))

(defn build-fn-schema
  "Build a Malli [:-> ...] schema form from a return type and argument types.

   (build-fn-schema s/Int [s/Int s/Int])
   => [:-> :int :int :int]

   (build-fn-schema {:id s/Int} [s/Str])
   => [:-> :string (schemallic.protocol/convert {:id s/Int})]"
  [return-type arg-types]
  (into [:->]
        (concat (map resolve/resolve-schema-type arg-types)
                [(resolve/resolve-schema-type return-type)])))

(defn build-multi-arity-schema
  "Build a Malli [:function ...] schema from multiple arity definitions.

   Each arity form is a list: (=> ReturnType ArgType1 ArgType2 ...)
   Symbols inside are resolved at macro time."
  [arity-forms]
  (into [:function]
        (map (fn [arity-form]
               (let [resolved (walk/postwalk resolve/resolve-symbol arity-form)
                     [_ ret & fargs] resolved]
                 (build-fn-schema ret fargs)))
             arity-forms)))
