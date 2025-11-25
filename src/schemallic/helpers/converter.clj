(ns schemallic.helpers.converter
  (:require
   [schema.core :as s]
   [schemallic.helpers.malli :refer [combine-branches]]))

(s/defn handle-eq [s]
  "Converts Schema EqSchema to Malli equality or function schema.
   Functions become [:fn function], literals become [:= literal]."
  (let [v (:v s)]
    (cond
      (fn? v) [:fn v]
      (coll? v) [:fn #(= % v)]
      (nil? v) [:nil]
      :else [:= v])))

(s/defn handle-enum [s]
  "Converts Schema EnumSchema to Malli enum schema.
   Takes the set of valid values and creates [:enum val1 val2 ...]."
  (into [:enum] (:vs s)))

(s/defn handle-maybe [f s]
  "Converts Schema Maybe to Malli maybe schema.
   Wraps the inner schema in [:maybe inner-schema]."
  [:maybe (f (:schema s))])

(s/defn handle-conditional [f s]
  "Converts Schema conditional to Malli or schema.
   Extracts schemas from predicate-schema pairs and combines them with [:or]."
  (combine-branches
   (map (comp f second) (:preds-and-schemas s))))

(s/defn handle-constrained [f s]
  "Converts Schema constrained to Malli :and schema.
   (s/constrained s/Int pos? even?) → [:and :int pos? even?]"
  (let [base-schema (.-schema s)           ; The base type (e.g., s/Int)
        predicate (.-postcondition s)]     ; Single predicate function
    ;; Build [:and base-type predicate] - no into needed!
    [:and (f base-schema) predicate]))

(s/defn handle-fn [s]
  "Converts function predicate to Malli function schema.
   Wraps the function in [:fn function]."
  [:fn s])

(s/defn handle-re [s]
  "Converts regex pattern to Malli regex schema.
   Wraps the pattern in [:re pattern]."
  [:re s])

(s/defn handle-set [f s]
  "Converts Schema set to Malli set schema.
   Takes first element as the set's element type: [:set element-type]."
  (let [elem (first s)]
    [:set (f elem)]))

(s/defn handle-vector [f s]
  "Converts Schema vector to Malli vector or tuple schema.
   Single element becomes [:vector element-type].
   Multiple elements become [:tuple type1 type2 ...]."
  (if (= 1 (count s))
    ;; Single element → vector
    [:vector (f (first s))]
    ;; Multiple elements → tuple
    (into [:tuple] (map f s))))

(s/defn handle-map [f s]
  "Converts Schema map to Malli map schema.
   Transforms {key schema} to [:map [key malli-schema] ...]."
  (into [:map]
        (map (fn [[k v]] [k (f v)])
             s)))

(s/defn handle-map-of [f s]
  "Converts Schema map-of to Malli map-of schema.
   Takes first key-value pair as types: [:map-of key-type value-type]."
  (let [[k v] (first s)]
    [:map-of (f k) (f v)]))