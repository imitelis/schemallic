(ns ^:no-doc schemallic.generator.core
  "Public entry point for the random-generation API.

   Orchestrates the lower-level generator namespaces into three top-level
   generators: random-schema (schema.core schemas), random-edn (EDN values),
   and random-data (data conforming to a given Malli schema, retried and
   optionally patched with a data-seed or seeded with a rand-seed)."
  (:require
   [malli.generator :refer [generator]]
   [schema.core :as s]
   [schemallic.error.core :refer [raise]]
   [schemallic.generator.depth :refer [random-depth-map]]
   [schemallic.generator.edn :refer [random-edn-map]]
   [schemallic.generator.error :refer [validate-keys-and-depth]]
   [schemallic.generator.retry :refer [retry-generate]]
   [schemallic.generator.schema :refer [random-schema-map]]
   [schemallic.operator.core :refer [malli-patch]]
   [schemallic.transforms.malli :refer [data->malli]]
   [schemallic.types.registry :as registry]))

(s/defn random-schema :- s/Schema
  "Generates a random schema map with the given number of keys and depth.
   Keys are random, values are random, but the number of keys and depth 
   are deterministic."
  ([]
   (random-schema 5 3))
  ([num-keys :- s/Int]
   (random-schema num-keys 3))
  ([num-keys :- s/Int
    depth    :- s/Int]
   (if-let [err (validate-keys-and-depth num-keys depth)]
     (raise :generator/invalid-args (:error err) (:context err))
     (random-schema-map num-keys depth random-schema))))

(s/defn random-edn :- {s/Keyword s/Any}
  "Generates a random EDN map with the given number of keys and depth.
   Keys are random keywords, and values are random EDN values, with the depth
   determining the level of nesting. The number of keys and depth are deterministic."
  ([]
   (random-edn 5 3))
  ([num-keys :- s/Int]
   (random-edn num-keys 3))
  ([num-keys :- s/Int
    depth :- s/Int]
   (if-let [err (validate-keys-and-depth num-keys depth)]
     (raise :generator/invalid-args (:error err) (:context err))
     (cond
       (zero? num-keys)
       {}

       (zero? depth)
       (random-edn-map num-keys)

       :else
       (random-depth-map num-keys depth random-edn)))))

(s/defn random-data :- s/Any
  "Generate a single random value that conforms to the given Malli schema.
   Retries on :malli.generator/such-that-failure so schemas with demanding
   such-that constraints (e.g. strictly increasing vectors) reliably produce
   data.

   If a data-seed is provided, it patches the schema with the seed constraints
   to ensure specific fields have fixed values. If a rand-seed is provided,
   generation is seeded (see retry-generate), making it reproducible. If the
   schema is nil, returns nil.

   The second arity accepts either a data-seed map or a numeric rand-seed."
  ([s :- (s/maybe s/Schema)]
   (random-data s nil nil))
  ([s :- (s/maybe s/Schema)
    x :- (s/cond-pre (s/maybe {s/Keyword s/Any})
                     (s/maybe s/Int))]
   (if (number? x)
     (random-data s nil x)
     (random-data s x nil)))
  ([s :- (s/maybe s/Schema)
    x :- (s/cond-pre (s/maybe {s/Keyword s/Any})
                     (s/maybe s/Int))
    rand-seed :- (s/maybe s/Int)]
   (random-data s x rand-seed nil))
  ([s :- (s/maybe s/Schema)
    x :- (s/cond-pre (s/maybe {s/Keyword s/Any})
                     (s/maybe s/Int))
    rand-seed :- (s/maybe s/Int)
    reg :- (s/maybe s/Any)]
   (when-not (nil? s)
     (let [data-seed      (when-not (number? x) x)
           seed-schema    (when data-seed (data->malli data-seed))
           patched-schema (if seed-schema (malli-patch s seed-schema) s)]
       (retry-generate (generator patched-schema {:registry (or reg registry/default-malli-registry)}) 100 rand-seed)))))
