(ns ^:no-doc schemallic.internals.fn-schema.build
  "Schema form construction: build `[:-> ...]` and `[:function ...]` Malli schemas."
  (:require
   [clojure.walk :as walk]
   [schema.core :as s]
   [schemallic.internals.fn-schema.resolve :as resolve]))

(s/defn build-fn-schema :- [s/Any]
  "Build a Malli `[:-> ...]` schema form from a return type and argument types.

   ```clojure
   (build-fn-schema s/Int [s/Int s/Int])
   => [:-> :int :int :int]

   (build-fn-schema {:id s/Int} [s/Str])
   => [:-> :string (schemallic.converter.protocol/convert {:id s/Int})]
   ```"
  [return-type :- s/Any
   arg-types :- [s/Any]]
  (into [:->]
        (concat (map resolve/resolve-schema-type arg-types)
                [(resolve/resolve-schema-type return-type)])))

(s/defn build-multi-arity-schema :- [s/Any]
  "Build a Malli `[:function ...]` schema from multiple arity definitions.

   Each arity form is a list: `(=> ReturnType ArgType1 ArgType2 ...)`.
   Symbols inside are resolved at macro time."
  [arity-forms :- [s/Any]]
  (into [:function]
        (map (fn [arity-form]
               (let [resolved (walk/postwalk resolve/resolve-symbol arity-form)
                     [_ ret & fargs] resolved]
                 (build-fn-schema ret fargs)))
             arity-forms)))
