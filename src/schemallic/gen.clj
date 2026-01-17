(ns schemallic.gen
  "Random schema and data generation for testing with Schemallic.

   This module provides utilities for generating random schemas and test data,
   useful for property-based testing, fuzzing, and development workflows.

   ## Quick Start

   (require '[schemallic.core :as s]
            '[schemallic.gen :as gen])

   ;; Generate random schemas
   (gen/gen-schema)           ; 5 keys, depth 3 (default)
   (gen/gen-schema 3 2)       ; 3 keys, depth 2

   ;; Generate random EDN data
   (gen/gen-edn)              ; 5 keys, depth 3 (default)
   (gen/gen-edn 4 1)          ; 4 keys, depth 1

   ;; Generate data from existing schemas
   (gen/gen-data User)        ; Generate data matching User schema

   ## Functions

   Random Schema Generation:
   - gen-schema     ; Generate random schema structures
   
   Random Data Generation:
   - gen-edn        ; Generate arbitrary EDN data
   - gen-data       ; Generate data matching a specific schema

   ## Use Cases

   Property-based Testing:
   (deftest user-serialization-test
     (doseq [user (repeatedly 100 #(gen/gen-data User))]
       (is (= user (deserialize (serialize user))))))

   API Fuzzing:
   (doseq [request (repeatedly 50 #(gen/gen-data CreateUserRequest))]
     (test-api-endpoint request))

   Development Data:
   (def sample-users (repeatedly 10 #(gen/gen-data User)))

   ## Configuration

   All generation functions support customization:
   - Number of keys in generated maps
   - Maximum nesting depth
   - Custom generators for specific schema types"
  (:require
   [schemallic.generator.core :refer [random-data
                                      random-edn
                                      random-schema]]))

;; Schemallic generators
(defn gen-schema
  "Generates a random schema map with a specified number of keys and depth.
   Each key can be optionally wrapped with s/optional-key, and values are
   recursively generated using random-schema and random-value constructors.
   
   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth"
  ([]
   (gen-schema 5 3))
  ([num-keys]
   (gen-schema num-keys 3))
  ([num-keys depth]
   (random-schema num-keys depth)))

(defn gen-edn
  "Generate a random EDN map with keyword keys and depth-safe nested values.
   
   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth"
  ([]
   (gen-edn 5 3))
  ([num-keys]
   (gen-edn num-keys 3))
  ([num-keys depth]
   (random-edn num-keys depth)))

(defn gen-data
  "Generate a single random value that conforms to a Schemallic schema.

   This is a thin wrapper around `random-data`, provided for consistency
   with other generators such as `gen-schema` and `gen-edn`.

   Can be called with 0 or 1 arguments:
   - 0 args: uses a default schema (`any?`)
   - 1 arg: a Schemallic schema used to generate a conforming value"
  ([]
   (gen-data any?))
  ([schema]
   (random-data schema)))