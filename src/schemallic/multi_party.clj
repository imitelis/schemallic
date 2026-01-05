(ns schemallic.multi-party
  (:require
   [schemallic.core :as s]))

(s/defn bool->str :- s/Str
  ([b :- s/Bool]
   (if b "true" "false"))

  ([b :- s/Bool prefix :- s/Str]
   (str prefix (if b "true" "false"))))

(bool->str true)
(bool->str false)

(bool->str true "Value: ")
(bool->str false "Value: ")

(s/defn sum :- s/Num
  ([a :- s/Num]
   a)

  ([a :- s/Num b :- s/Num]
   (+ a b))

  ([a :- s/Num b :- s/Num c :- s/Num]
   (+ a b c)))

(sum 5.0)
(sum 3.2 4.0)
(sum 1.4 2.1 3.4)

(s/defn greet :- s/Str
  ([name :- s/Str]
   (greet name "Hello"))

  ([name :- s/Str greeting :- s/Str]
   (str greeting ", " name)))

(greet "Alice")
(greet "Alice" "Hi")

(s/defn make-vec :- [s/Int]
  ([x :- s/Int]
   [x])

  ([x :- s/Int y :- s/Int]
   [x y]))

(make-vec 10)
(make-vec 5 15)

(s/defn between? :- s/Bool
  ([x :- s/Int min :- s/Int max :- s/Int]
   (<= min x max))

  ([x :- s/Int max :- s/Int]
   (between? x 0 max)))

(between? 5 1 10)
(between? 0 1 10)
(between? 7 10)
(between? -1 10)

(s/def Person
  (with-meta
    {:name s/Str
     :age s/Int}
    {:doc "A simple schema for a person"}))

(meta Person)