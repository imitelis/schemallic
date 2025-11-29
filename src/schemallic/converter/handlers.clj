(ns schemallic.converter.handlers
  (:require
   [schema.core :as s]
   [schemallic.converter.helpers :refer [combine-branches]]))

(s/defn handle-pred [p]
  "Converts Schema predicate to Malli :fn schema.
  (s/pred pos?) → [:fn pos?]"
  [:fn (:p? p)])

(s/defn handle-constrained [f s]
  "Converts Schema constrained to Malli :and schema.
   (s/constrained s/Int pos? even?) → [:and :int pos? even?]"
  (let [b (.-schema s)
        p (.-postcondition s)
        c (f b)]
    (if (and (vector? c) (= :map (first c)))
      [:and (into [:map {:closed true}] (rest c)) [:fn p]]
      [:and c [:fn p]])))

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

(s/defn handle-cond-pre [f s]
  "Converts a conditional Schema (predicate-schema pairs) to a Malli schema.
   Maps each branch through `f` and combines them with `:or` correctly."
  (let [b (map f (:schemas s))]
    (into [:or] b)))

(s/defn handle-conditional [f s]
  "Converts Schema conditional to Malli or schema.
   Extracts schemas from predicate-schema pairs and combines them with [:or]."
  (combine-branches
   (map (comp f second) (:preds-and-schemas s))))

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
   Returns [:set element-types...] for one or more elements."
  (if (empty? s)
    [:set]
    (into [:set] (map f s))))

(s/defn handle-vector [f s]
  "Converts Schema vector to Malli vector or tuple schema.
   Single element becomes [:vector element-type].
   Multiple elements become [:tuple type1 type2 ...]."
  (cond
    (empty? s) [:vector]
    (= 1 (count s)) [:vector (f (first s))]
    :else (into [:tuple] (map f s))))

(s/defn handle-map-of [f s]
  "Converts Schema map-of to Malli map-of schema.
   Takes first key-value pair as types: [:map-of key-type value-type].
   Empty map returns [:map-of]."
  (if (empty? s)
    [:map-of]
    (let [[k v] (first s)]
      [:map-of (f k) (f v)])))

(s/defn handle-map [f s]
  "Converts Schema map to Malli map schema.
   Transforms {key schema} to [:map [key malli-schema] ...]."
  (into [:map]
        (map (fn [[k v]] [k (f v)])
             s)))