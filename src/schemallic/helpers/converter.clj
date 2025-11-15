(ns schemallic.helpers.converter 
  (:require
   [schemallic.helpers.malli :refer [combine-branches]]))

(defn handle-eq
  [s]
  (if (fn? (:v s))
    [:fn (:v s)]
    [:= (:v s)]))

(defn handle-enum
  [s]
  (into [:enum] (:vs s)))

(defn handle-maybe
  [f s]
  [:maybe (f (.-schema s))])

(defn handle-conditional 
  [f s]
  (combine-branches
   (map (comp f second) (:preds-and-schemas s))))

(defn handle-fn [s]
  [:fn s])

(defn handle-re [s]
  [:re s])

(defn handle-set 
  [f s]
  (let [elem (first s)]
    [:set (f elem)]))

(defn handle-vector [f s]
  (if (= 1 (count s))
    ;; Single element → vector
    [:vector (f (first s))]
    ;; Multiple elements → tuple
    (into [:tuple] (map f s))))

(defn handle-map
  [f s]
  (into [:map]
        (map (fn [[k v]] [k (f v)])
             s)))

(defn handle-map-of
  [f s]
  (let [[k v] (first s)]
    [:map-of (f k) (f v)]))