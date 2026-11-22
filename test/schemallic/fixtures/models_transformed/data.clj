(ns schemallic.fixtures.models-transformed.data)

;; Primitive types
(def prim-str
  {:input "hello"
   :output "hello"
   :invalid 42})
(def prim-int
  {:input "42"
   :output 42
   :invalid "not-an-int"})
(def prim-num
  {:input "3.14"
   :output 3.14
   :invalid "not-a-number"})
(def prim-bool
  {:input "true"
   :output true
   :invalid "not-a-bool"})
(def prim-keyword
  {:input "active"
   :output :active
   :invalid 42})
(def prim-uuid
  {:input "550e8400-e29b-41d4-a716-446655440000"
   :output #uuid "550e8400-e29b-41d4-a716-446655440000"
   :invalid "not-a-uuid"})
(def prim-inst
  {:input "2024-01-01T00:00:00Z"
   :output (java.time.Instant/parse "2024-01-01T00:00:00Z")
   :invalid "not-a-date"})

;; Constrained types
(def const-positive-int
  {:input "42"
   :output 42
   :invalid "-3"})
(def const-non-empty-string
  {:input "abc"
   :output "abc"
   :invalid ""})
(def const-email
  {:input "bob@example.com"
   :output "bob@example.com"
   :invalid "not-an-email"})

;; Map schemas
(def opt-user
  {:input {:id "5" :junk "ignored"}
   :output {:id 5}
   :invalid {:id "not-an-int"}})

(def with-default
  {:input {:id "1"}
   :output {:id 1 :age 7}
   :invalid {:id "not-an-int"}})

(def address
  {:input {:street "1 Main" :city "Springfield" :zip "12345"}
   :output {:street "1 Main" :city "Springfield" :zip "12345"}
   :invalid {:street "1 Main" :city "Springfield"}})

(def person
  {:input {:name "Jo" :address {:street "1 Main" :city "Springfield" :zip "12345"}}
   :output {:name "Jo" :address {:street "1 Main" :city "Springfield" :zip "12345"}}
   :invalid {:name "Jo" :address {:street "1 Main"}}})

(def string-to-int-map
  {:input {"a" "1" "b" "2"}
   :output {"a" 1 "b" 2}
   :invalid ["not-a-map"]})

(def user-profile
  {:input {:username "jo" :email "bob@example.com"}
   :output {:username "jo" :email "bob@example.com"}
   :invalid {:username "jo" :email "bob@example.com" :age "not-an-int"}})

(def map-of-maps
  {:input {:a {"x" "1"}}
   :output {:a {"x" 1}}
   :invalid [:not-a-map]})

;; Collection schemas
(def tagged
  {:input {:id "550e8400-e29b-41d4-a716-446655440000" :tags ["a" "b"]}
   :output {:id #uuid "550e8400-e29b-41d4-a716-446655440000" :tags ["a" "b"]}
   :invalid {:id "not-a-uuid" :tags ["a"]}})

(def bounded-vector
  {:input ["3" "5"]
   :output [3 5]
   :invalid ["3" "50"]})

(def coordinate
  {:input ["1.5" "2.5"]
   :output [1.5 2.5]
   :invalid ["1.5" "-2.5"]})

(def set-keywords
  {:input #{"a" "b"}
   :output #{:a :b}
   :invalid #{"a" 42}})
(def set-ints
  {:input #{"1" "2"}
   :output #{1 2}
   :invalid #{"1" "x"}})

(def tuple-mixed
  {:input ["1" "hi" "on"]
   :output [1 "hi" :on]
   :invalid ["x" "hi" :on]})
(def nested-tuple
  {:input [["1" "a"] ["2" "b"]]
   :output [[1 "a"] [2 "b"]]
   :invalid [["1" "a"] ["x" "b"]]})

(def vec-maps
  {:input [{:id "1" :sku "A1"}]
   :output [{:id 1 :sku "A1"}]
   :invalid [{:id "not-an-int" :sku "A1"}]})

;; Schema combinators
(def status-enum
  {:input "active"
   :output :active
   :invalid "bogus"})

(def lit-keyword
  {:input "active"
   :output :active
   :invalid "bogus"})
(def lit-int
  {:input "42"
   :output 42
   :invalid "41"})

(def maybe-num
  {:input nil
   :output nil
   :invalid "not-a-number"})

(def cond-pre-str-or-int
  {:input "hello"
   :output "hello"
   :invalid {:not "a string or int"}})

(def recursive-list
  {:input {:value "1" :next {:value "2" :next nil}}
   :output {:value 1 :next {:value 2 :next nil}}
   :invalid {:value "x"}})
