(ns schemallic.helpers.converter
  (:require
   [schemallic.helpers.malli :refer [combine-branches]]))

;; Converts Schema EqSchema to Malli equality or function schema.
;; Functions become [:fn function], literals become [:= literal].
(defn handle-eq
  [s]
  (if (fn? (:v s))
    [:fn (:v s)]
    [:= (:v s)]))

;; Converts Schema EnumSchema to Malli enum schema.
;; Takes the set of valid values and creates [:enum val1 val2 ...].
(defn handle-enum
  [s]
  (into [:enum] (:vs s)))

;; Converts Schema Maybe to Malli maybe schema.
;; Wraps the inner schema in [:maybe inner-schema].
(defn handle-maybe
  [f s]
  [:maybe (f (:schema s))])

;; Converts Schema conditional to Malli or schema.
;; Extracts schemas from predicate-schema pairs and combines them with [:or].
(defn handle-conditional
  [f s]
  (combine-branches
   (map (comp f second) (:preds-and-schemas s))))

;; Converts function predicate to Malli function schema.
;; Wraps the function in [:fn function].
(defn handle-fn
  [s]
  [:fn s])

;; Converts regex pattern to Malli regex schema.
;; Wraps the pattern in [:re pattern].
(defn handle-re
  [s]
  [:re s])

;; Converts Schema set to Malli set schema.
;; Takes first element as the set's element type: [:set element-type].
(defn handle-set
  [f s]
  (let [elem (first s)]
    [:set (f elem)]))

;; Converts Schema vector to Malli vector or tuple schema.
;; Single element becomes [:vector element-type].
;; Multiple elements become [:tuple type1 type2 ...].
(defn handle-vector
  [f s]
  (if (= 1 (count s))
    ;; Single element → vector
    [:vector (f (first s))]
    ;; Multiple elements → tuple
    (into [:tuple] (map f s))))

;; Converts Schema map to Malli map schema.
;; Transforms {key schema} to [:map [key malli-schema] ...].
(defn handle-map
  [f s]
  (into [:map]
        (map (fn [[k v]] [k (f v)])
             s)))

;; Converts Schema map-of to Malli map-of schema.
;; Takes first key-value pair as types: [:map-of key-type value-type].
(defn handle-map-of
  [f s]
  (let [[k v] (first s)]
    [:map-of (f k) (f v)]))