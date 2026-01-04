(ns schemallic.utils.converter
  (:require
   [clojure.string :as string]
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]])
  (:import
   [java.util.regex Pattern]))

(defn dummy-fn [] 42)

(s/defn malli= :- s/Bool
  ([a b] (malli= a b 0))
  ([a :- MalliObject
    b :- MalliObject
    depth :- s/Int]
   (let [indent (string/join (repeat depth "  "))
         print-debug (fn [& args]
                       (apply println indent args))]
     (cond
       ;; regex case
       (and (instance? Pattern a)
            (instance? Pattern b))
       (let [res (= (str a) (str b))]
         (when-not res (print-debug "Regex mismatch:" a b))
         res)

       ;; function case
       (and (fn? a) (fn? b)) true

       ;; :re vector
       (and (vector? a) (vector? b)
            (= :re (first a)) (= :re (first b)))
       (malli= (second a) (second b) (inc depth))

       ;; :enum vector
       (and (vector? a) (vector? b)
            (= :enum (first a)) (= :enum (first b)))
       (let [res (= (set (rest a)) (set (rest b)))]
         (when-not res (print-debug "Enum mismatch:" a b))
         res)

       ;; :map vector
       (and (vector? a) (vector? b)
            (= :map (first a)) (= :map (first b)))
       (let [fields-a (rest a)
             fields-b (rest b)
             keys-a (map first fields-a)
             keys-b (map first fields-b)]
         (cond
           (not= (set keys-a) (set keys-b))
           (do (print-debug "Different map keys:" (set keys-a) (set keys-b))
               false)

           :else
           (every? (fn [k]
                     (let [fa (second (first (filter #(= (first %) k) fields-a)))
                           fb (second (first (filter #(= (first %) k) fields-b)))]
                       (if (malli= fa fb (inc depth))
                         true
                         (do (print-debug "Mismatch at key:" k)
                             false))))
                   keys-a)))

       ;; generic vector
       (and (vector? a) (vector? b))
       (let [res (and (= (count a) (count b))
                      (every? true? (map #(malli= %1 %2 (inc depth)) a b)))]
         (when-not res (print-debug "Vector mismatch:" a b))
         res)

       ;; generic collection
       (and (coll? a) (coll? b))
       (let [res (and (= (count a) (count b))
                      (every? true? (map #(malli= %1 %2 (inc depth)) a b)))]
         (when-not res (print-debug "Coll mismatch:" a b))
         res)

       ;; fallback
       :else
       (let [res (= a b)]
         (when-not res (print-debug "Value mismatch:" a b))
         res)))))
