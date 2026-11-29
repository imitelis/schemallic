(ns schemallic.gen
  "Random schema and data generation for testing with Schemallic.

   This module provides utilities for generating random schemas and test data,
   useful for property-based testing, fuzzing, and development workflows.

   Generated keys, values, and structures are highly random - expect anything
   from plain keywords to optional keys, regex patterns, enums, uuids, instants,
   nested maps, and more. Plain strings are sampled alphanumeric text, not
   human words. Unseeded examples show representative shapes; values vary per run.

   gen-data works with both Schemallic-defined schemas (via s/def) and plain
   Clojure maps using Schemallic types directly. gen-schema and gen-edn take
   no schema input.

   ## Quick Start

   ```clojure
   (require '[schemallic.core :as s]
            '[schemallic.gen :as g])

   (g/gen-schema)
   (g/gen-schema 3 2)

   (g/gen-edn)
   (g/gen-edn 4 1)

   (s/def User {:id s/Int :name s/Str})
   (g/gen-data User 1)
   (g/gen-data {:id s/Int :name s/Str} 1)
   ```

   The first `gen-schema` call uses the defaults of 5 keys and depth 3; the
   second uses 3 keys and depth 2. The first `gen-edn` call also uses 5 keys
   and depth 3; the second uses 4 keys and depth 1.

   `User` can be a Schemallic-defined schema created with `s/def` or a direct
   map.     **Result:** `{:id -8522515, :name \"n2IQ6opic1Pj8\"}` with seed 1. The
   direct-map call has the same shape.

   ## Functions

   Generation:
   - `gen-schema`: Generate random schema structures
   - `gen-edn`: Generate arbitrary EDN data
   - `gen-data`: Generate data matching a specific schema"
  (:require
   [schema.core :as s]
   [schemallic.converter.protocol :as p]
   [schemallic.generator.core :refer [random-data random-edn random-schema]]
   [schemallic.types.schema :refer [SObject]]))

;; Generation

(s/defn gen-schema :- s/Schema
  "Generates a random schema map with a specified number of keys and depth.
   Each key can be optionally wrapped with s/optional-key, and values are
   recursively generated using random-schema and random-value constructors.

   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth

   ## Examples

   Default schema generation:

   ```clojure
   (g/gen-schema)
   ```

       **Result:** a map such as `{:e0u0vz8 s/Int, :l3r6d5v s/Str, #schema.core.OptionalKey{:k :sdvup} s/Any, ...}`. The `#schema.core.OptionalKey{:k :sdvup}` entry comes from `(s/optional-key :sdvup)`.

   Custom number of keys and depth:

   ```clojure
   (g/gen-schema 3 1)
   ```

       **Result:** a map such as `{:a6ss37y {:baa82lb s/Int}, :j5qc6eg s/Str, :rdedw s/Bool}`.

    **Args:**
   - num-keys: Number of keys in the schema (default: 5)
   - depth: Maximum nesting depth (default: 3)

       **Returns:** A random schema map."
  ([]
   (gen-schema 5 3))
  ([num-keys :- s/Int]
   (gen-schema num-keys 3))
  ([num-keys :- s/Int
    depth :- s/Int]
   (random-schema num-keys depth)))

(s/defn gen-edn :- {s/Keyword s/Any}
  "Generate a random EDN map with keyword keys and depth-safe nested values.

   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth

   ## Examples

   Default EDN generation:

   ```clojure
   (g/gen-edn)
   ```

       **Result:** a map such as `{:kx5a0c 57, :g4u4 \"dwb08g6\", :okrba9 {:befhv9x true}, ...}`.

   Custom number of keys and depth:

   ```clojure
   (g/gen-edn 2 1)
   ```

       **Result:** a map such as `{:d2t3mn7 {:x94c #inst \"2026-01-03T04:50:25.325-00:00\"}, :rm0zg :ylpd8ls}`.

    **Args:**
   - num-keys: Number of keys in the EDN map (default: 5)
   - depth: Maximum nesting depth (default: 3)

       **Returns:** A random EDN map."
  ([]
   (gen-edn 5 3))
  ([num-keys :- s/Int]
   (gen-edn num-keys 3))
  ([num-keys :- s/Int
    depth :- s/Int]
   (random-edn num-keys depth)))

(s/defn gen-data :- s/Any
  "Generate a single random value that conforms to a Schemallic schema.

   This is a thin wrapper around `random-data`, provided for consistency
   with other generators such as `gen-schema` and `gen-edn`.

   With no args, generates from `any?`; Malli may have no generator for the
   resulting form and throw. Pass a schema for reliable generation.

   ## Examples

   Generate data for a predefined schema:

   ```clojure
   (g/gen-data User)
   ```

       **Result:** a map such as `{:id -8522515, :name \"n2IQ6opic1Pj8\"}`.

   Generate data with fixed values:

   ```clojure
   (g/gen-data User {:id 99} 1)
   ```

       **Result:** `{:id 99, :name \"n2IQ6opic1Pj8\"}`.

   Generate data deterministically (same value every run):

   ```clojure
   (g/gen-data User 1)
   ```

       **Result:** `{:id -8522515, :name \"n2IQ6opic1Pj8\"}`.

    **Args:**
   - schema: The base Schemallic schema (or direct map) to generate data for.
   - seed: An optional map of seed data to include in the generated data,
     or a numeric seed that makes generation deterministic.
   - rand-seed: An optional numeric seed for deterministic generation.
   - registry: An optional registry for resolving custom types.

       **Returns:** Random data conforming to the schema, with the seed data included."
  ([]
   (gen-data any?))
  ([schema :- SObject]
   (gen-data schema nil))
  ([schema :- SObject
    x :- (s/cond-pre (s/maybe {s/Keyword s/Any})
                     (s/maybe s/Int))]
   (if (number? x)
     (random-data (p/convert schema) nil x)
     (random-data (p/convert schema) x)))
  ([schema :- SObject
    x :- (s/cond-pre (s/maybe {s/Keyword s/Any})
                     (s/maybe s/Int))
    rand-seed :- (s/maybe s/Int)]
   (random-data (p/convert schema)
                (when-not (number? x) x)
                rand-seed))
  ([schema :- SObject
    x :- (s/cond-pre (s/maybe {s/Keyword s/Any})
                     (s/maybe s/Int))
    rand-seed :- (s/maybe s/Int)
    reg :- (s/maybe s/Any)]
   (random-data (p/convert schema)
                (when-not (number? x) x)
                rand-seed
                reg)))
