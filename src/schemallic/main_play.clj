(ns schemallic.main-play
  (:require
   [clojure.test.check.generators :as tcg]
   [malli.generator :as mg]
   [schemallic.core :as s]
   [schemallic.fixtures.models.schema :as c]))

#_(s/def Shape
    "asadasd"
    (with-meta
      {:type s/Str
       :coordinates [s/Int]}
      {:doc "DSUUF"}))

#_(Shape)

#_(meta Shape)

#_(s/form Shape)

#_(s/def starting-shape :- Shape
    {:type "123"
     :coordinates [23.1 45]})

#_(s/def ^:closed Employer
    {:name s/Str
     :industry {:age s/Int
                :size s/Int
                :info {:name s/Str}}
     :size s/Int
     :shape Shape})

#_(println "Malli form:" (s/form Employer))

#_(s/def an-employer :- Employer
    {:name "Initech"
     :industry {:age 12
                :size 12
                :info {:name "hey"
                       :age 12}}
     :size 5000
     :shape :nope})

;; Single arity with docstring
(s/defn add :- s/Num
  "Adds two numbers together"
  [x :- s/Num y :- s/Num]
  (+ x y))

(add 2.0 1.2)

;; Multi-arity with docstring  
(s/defn greet :- s/Str
  "Greets a person with optional formatting"
  ([name :- s/Str]
   (str "Hello " name))
  ([first :- s/Str last :- s/Str]
   (str "Hello " first " " last)))

(greet "Alice")
(greet "Alice" "Smith")

;; Without docstring (still works)
(s/defn multiply :- s/Num
  [x :- s/Num y :- s/Num]
  (* x y))

(multiply 2.0 5.6)

;; Without return type but with docstring
(s/defn log-message
  "Logs a message to stdout"
  [msg :- s/Str]
  (println msg))

(log-message "This is a test log.")
