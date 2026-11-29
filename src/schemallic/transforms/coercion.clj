(ns ^:no-doc schemallic.transforms.coercion
  "Coercion transformers for Schemallic schemas.
   Provides configurable Malli transformers for decoding/coercing external data."
  (:require
   [malli.transform :as mt]
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(defprotocol CoercionTransformer
  "Protocol for custom coercion transformers.
   Allows swapping the default transformer for custom behavior."
  (build-transformer [this]
    "Returns a Malli Transformer instance."))

(defrecord DefaultCoercionTransformer []
  CoercionTransformer
  (build-transformer [_]
    (let [base-transformer (mt/transformer
                            (mt/string-transformer)
                            (mt/default-value-transformer)
                            (mt/collection-transformer)
                            (mt/strip-extra-keys-transformer))
          uuid-decoder (fn [x]
                         (if (string? x)
                           (try (java.util.UUID/fromString x)
                                (catch Exception _ x))
                           x))
          inst-decoder (fn [x]
                         (if (string? x)
                           (try (java.time.Instant/parse x)
                                (catch Exception _ x))
                           x))
          number-decoder (fn [x]
                           (if (string? x)
                             (try (Double/parseDouble x)
                                  (catch Exception _ x))
                             x))
          custom-decoders {:uuid uuid-decoder
                           :inst inst-decoder
                           :number number-decoder
                           'uuid? uuid-decoder
                           'inst? inst-decoder
                           'number? number-decoder}]
      (mt/transformer base-transformer
                      {:decoders custom-decoders}))))

(def default-coercion-transformer
  "Default coercion transformer instance.
    Handles string->int/double/bool/keyword/uuid/inst, default values,
    collections, and extra key stripping."
  (->DefaultCoercionTransformer))

(s/defn build-coercion-transformer :- MObject
  "Build a Malli transformer from a CoercionTransformer implementation.
         **Args:** transformer (CoercionTransformer protocol implementor)
         **Returns:** Malli Transformer"
  [transformer :- CoercionTransformer]
  (build-transformer transformer))

(def default-malli-transformer
  "Malli Transformer built once from default-coercion-transformer.
    Constant across calls, so decode/coerce don't rebuild it per invocation."
  (build-coercion-transformer default-coercion-transformer))