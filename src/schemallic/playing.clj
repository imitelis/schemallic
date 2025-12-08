(ns schemallic.playing
  (:require
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.core :as s]
   [schemallic.interop.malli :refer [unwrap-primitives]]))

;; Define valid functions that will fail at runtime
(s/defn runtime-bool-test :- s/Bool
  [should-fail?]
  (if should-fail? "fail" true))

(s/defn my-func
  :- s/Bool
  [x :- s/Int
   y :- s/Str]
  (and (pos? x) (string? y)))

(s/defn bool-func :- s/Bool
  []
  "kaka")

(bool-func)

(println "Debug s/Bool:")
(println "s/Bool value:" s/Bool)
(println "s/Bool converted to malli:" (-> s/Bool schema->malli unwrap-primitives))
(println "false validates against malli schema:" (m/validate (-> s/Bool schema->malli unwrap-primitives) false))

(s/defn string-func :- s/Str
  [x :- s/Int]
  x)

(string-func 0)

(s/def User {:id s/Int :name s/Str})

(s/defn user-func :- User
  []
  "not a user")

(user-func)

(try
  (println "Testing bool-func (should fail):")
  (bool-func)
  (catch Exception e
    (println "✓ Caught return validation error:" (.getMessage e))))

(try
  (println "Testing string-func (should fail):")
  (string-func 42)
  (catch Exception e
    (println "✓ Caught return validation error:" (.getMessage e))))

(try
  (println "Testing user-func (should fail):")
  (user-func)
  (catch Exception e
    (println "✓ Caught return validation error:" (.getMessage e))))

(println "my-func results:")
(println (my-func 5 "as"))

;; Define custom schemas using your s/def macro
(s/def Post {:title s/Str :author User :content s/Str})

;; Test 1: Function with custom schema as parameter
(s/defn greet-user :- s/Str
  [user :- User]
  (str "Hello, " (:name user) "!"))

;; Test 2: Function with custom schema as return type
(s/defn create-user :- User
  [id :- s/Int name :- s/Str]
  {:id id :name name})

;; Test 3: Function with both custom schemas
(s/defn create-post :- Post
  [title :- s/Str user :- User content :- s/Str]
  {:title title :author user :content content})

;; Test the functions
(println "Testing custom schemas in functions:")

(let [user (create-user 1 "Alice")]
  (println "Created user:" user)
  (println "Greeting:" (greet-user user))

  (let [post (create-post "My First Post" user "Hello World!")]
    (println "Created post:" post)))

;; Test validation failures
(try
  (greet-user {:id "invalid" :name 123})  ; Should fail validation
  (catch Exception e
    (println (.getMessage e))))

;; Test validation failures
(println "\n=== Testing Validation Failures ===")

;; Test 1: Invalid input to greet-user (not a User schema)
(println "\nTest 1: Invalid input to greet-user")
(try
  (greet-user {:id "invalid" :name 123})  ; Wrong types
  (catch Exception e
    (println "✓ Caught input validation error:" (.getMessage e))))

(try
  (greet-user {:missing-id 1 :name "Bob"})  ; Wrong keys
  (catch Exception e
    (println "✓ Caught input validation error:" (.getMessage e))))

(try
  (greet-user "not-a-map-at-all")  ; Wrong type entirely
  (catch Exception e
    (println "✓ Caught input validation error:" (.getMessage e))))

;; Test 2: Invalid return from create-user (not a User schema)
(println "\nTest 2: Invalid return from create-user")
(s/defn bad-create-user :- User
  [id :- s/Int name :- s/Str]
  {:wrong-key id :wrong-name name})  ; Returns wrong structure

(try
  (bad-create-user 1 "Alice")
  (catch Exception e
    (println "✓ Caught return validation error:" (.getMessage e))))

;; Test 3: Invalid return type (completely wrong)
(s/defn very-bad-create-user :- User
  [id :- s/Int name :- s/Str]
  "I should return a User but I'm returning a string!")  ; Wrong type entirely

(try
  (very-bad-create-user 1 "Alice")
  (catch Exception e
    (println "✓ Caught return validation error:" (.getMessage e))))

;; Test 4: Valid data should work fine
(println "\nTest 4: Valid data (should work)")
(try
  (let [valid-user (create-user 42 "Charlie")]
    (println "✓ Valid user created:" valid-user)
    (println "✓ Valid greeting:" (greet-user valid-user)))
  (catch Exception e
    (println "✗ Unexpected error:" (.getMessage e))))