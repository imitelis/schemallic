(ns schemallic.main-play
  (:require
   [clojure.test.check.generators :as tcg]
   [malli.generator :as mg]
   [schemallic.core :as s]
   [schemallic.fixtures.models.schema :as c]))

;; Testing def with docstrings
(s/def user-config :- {:port s/Int :host s/Str}
  "Application configuration with port and host settings"
  {:port 3000 :host "localhost"})

(s/def max-retries :- s/Int
  "Maximum number of retry attempts for failed operations"
  5)

(s/def api-endpoints :- [s/Str]
  "List of available API endpoints for the service"
  ["/users" "/posts" "/comments"])

(s/def database-url :- s/Str
  "Connection string for the primary database"
  "postgresql://localhost:5432/myapp")

;; Check that the docstrings are accessible
(println "user-config docstring:" (-> #'user-config meta :doc))
(println "max-retries docstring:" (-> #'max-retries meta :doc))

;; Testing all possible def variations

;; 1. Regular def without typing (just value)
(s/def simple-value 42)

;; 2. Regular def with docstring (no typing)  
(s/def timeout-ms
  "Request timeout in milliseconds"
  5000)

;; 3. Regular def with metadata and docstring
(s/def ^{:author "me" :version "1.0"} cache-size
  "Maximum number of items in cache"
  1000)

;; 4. Schema definitions (with metadata)
(s/def ^:closed StrictUser {:id s/Int :name s/Str})
(s/def ^:open FlexibleUser {:id s/Int :name s/Str :email s/Str})

StrictUser

;; 5. Schema with with-meta and docstring in metadata
(s/def UserProfile
  (with-meta
    {:id s/Int
     :profile {:name s/Str :age s/Int}
     :preferences {:theme s/Str}}
    {:doc "Complete user profile schema with nested data"}))

UserProfile

(meta UserProfile)

;; 6. Typed variables with all combinations
(s/def typed-simple :- s/Int 100)

(s/def typed-with-doc :- s/Str
  "A configuration string value"
  "production")

(s/def ^{:env "prod"} typed-with-meta :- {:host s/Str :port s/Int}
  "Database connection configuration"
  {:host "localhost" :port 5432})

;; 7. Complex nested schemas
(s/def Address {:street s/Str :city s/Str :zip s/Str})

(s/def Company
  (with-meta
    {:name s/Str
     :employees [UserProfile]
     :headquarters Address}
    {:doc "Company schema with nested user profiles and address"}))

;; Test accessing all metadata and docstrings
(println "\nTesting metadata access:")
(println "simple-value:" simple-value)
(println "timeout-ms:" timeout-ms "doc:" (-> #'timeout-ms meta :doc))
(println "cache-size doc:" (-> #'cache-size meta :doc))
(println "cache-size author:" (-> #'cache-size meta :author))
(println "UserProfile doc from schema meta:" (-> UserProfile meta :doc))
(println "typed-with-doc:" typed-with-doc "doc:" (-> #'typed-with-doc meta :doc))
(println "typed-with-meta env:" (-> #'typed-with-meta meta :env))
(println "Company doc:" (-> Company meta :doc))