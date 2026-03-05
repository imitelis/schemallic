(ns schemallic.main-play
  (:require
   [schemallic.checks.schema :refer [single-element-set? valid-schema-vector?]]
   [schemallic.converter.helpers :refer [map-of-schema?]]
   [schemallic.core :as s]
   [schemallic.transform.malli :refer [literal->malli]]))

;; Testing def with docstrings
(s/def user-config :- {:port s/Int :host s/Str}
  "Application configuration with port and host settings"
  {:port 3000 :host "localhost"})

user-config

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

cache-size

;; 4. Schema definitions (with metadata)
(s/def ^:closed StrictUser {:id s/Int :name s/Str})

(s/def ^:open FlexibleUser {:id s/Int :name s/Str :email s/Str})

StrictUser
FlexibleUser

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

(s/def aUser
  {:id s/Uuid
   :credentials {:username s/Str :password-hash s/Str}
   :profile {:name s/Str :email s/Str}})

;; Combine both approaches!
(s/def ^{:env "production" :critical true} UserAccount
  "Critical user account schema for production"
  (with-meta
    {:id s/Uuid
     :credentials {:username s/Str :password-hash s/Str}
     :profile {:name s/Str :email s/Str}}
    {:doc "Schema defines user account structure with credentials"
     :examples [{:id #uuid "123e4567-e89b-12d3-a456-426614174000"
                 :credentials {:username "alice" :password-hash "hashed"}
                 :profile {:name "Alice Smith" :email "alice@example.com"}}]
     :validation-rules ["Password hash required" "Email must be valid"]}))

UserAccount

;; Access variable metadata
(-> #'UserAccount meta :env)                ; "production"
(-> #'UserAccount meta :doc)                ; "Critical user account schema..."

;; Access schema metadata  
(-> UserAccount meta :doc)                  ; "Schema defines user account..."
(-> UserAccount meta :examples)            ; Vector of example data
(-> UserAccount meta :validation-rules)    ; Vector of rules

(s/def UserProfile
  (with-meta
    {:id s/Int :profile {:name s/Str :age s/Int}}
    {:doc "Complete user profile schema"}))
UserProfile

(s/def UserAccount
  (with-meta
    {:id s/Uuid :profile {:name "borger" :age s/Int}}
    {:doc "..." :examples [:nopers]}))
UserAccount

(meta UserProfile)     ; {:doc "Complete user profile schema"}
(meta UserAccount)

;; optional-key

;; via the handle-map function directly
(let [test-map {:a s/Str
                (s/optional-key :b) s/Int
                (s/optional-key :c) s/Bool}
      result (schemallic.converter.handlers/handle-map test-map schemallic.converter.core/s->m)]
  (println "Direct test result:" result)
  (count result))

(s/def OptComplexUser
  {:id s/Int
   :profile {:name s/Str
             (s/optional-key :avatar) s/Str}
   (s/optional-key :settings) {:theme s/Str
                               (s/optional-key :notifications) s/Bool
                               (s/optional-key :privacy) {s/Keyword s/Bool}}
   (s/optional-key :social) [(s/maybe s/Str)]})

(s/def singleset #{s/Bool})

singleset

(s/def myset #{(s/cond-pre s/Str s/Int)})

myset

