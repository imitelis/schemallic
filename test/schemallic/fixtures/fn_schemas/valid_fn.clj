(ns schemallic.fixtures.fn-schemas.valid-fn
  (:require
   [clojure.string]))

;; single-arity functions
(def int->str (fn [i] (str (cast Long i))))
(def str+int->bool (fn [s n] (= (count (cast String s)) (cast Long n))))
(def str->str (fn [s] (clojure.string/upper-case (cast String s))))
(def int+int->int (fn [a b] (+ (cast Long a) (cast Long b))))
(def bool->keyword (fn [b] (if (cast Boolean b) :yes :no)))

;; multi-arity functions, one arity per row
(def multi-str-str1 (fn [s] (clojure.string/upper-case (cast String s))))
(def multi-str-str2 (fn [s n] (str (cast String s) (inc (cast Long n)))))
(def multi-int-int1 (fn [a b] (+ (cast Long a) (cast Long b))))
(def multi-int-int2 (fn [s] (clojure.string/upper-case (cast String s))))
