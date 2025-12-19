(ns schemallic.converter.handlers
  (:require
   [schema.core :as s]
   [schemallic.interop.malli :refer [combine-branches]]))

(s/defn handle-pred [pred]
  "Converts Schema predicate to Malli :fn schema.
  (s/pred pos?) → [:fn pos?]"
  [:fn (:p? pred)])

(s/defn handle-constrained [func schema]
  "Converts Schema constrained to Malli :and schema.
   (s/constrained s/Int pos? even?) → [:and :int pos? even?]"
  (let [base-schema (.-schema schema)
        post-cond (.-postcondition schema)
        converted-schema (func base-schema)]
    (if (and (vector? converted-schema) (= :map (first converted-schema)))
      [:and (into [:map {:closed true}] (rest converted-schema)) [:fn post-cond]]
      [:and converted-schema [:fn post-cond]])))

(s/defn handle-eq [schema]
  "Converts Schema EqSchema to Malli equality or function schema.
   Functions become [:fn function], literals become [:= literal]."
  (let [v (:v schema)]
    (cond
      (fn? v) [:fn v]
      (coll? v) [:fn #(= % v)]
      (nil? v) [:nil]
      :else [:= v])))

(s/defn handle-enum [schema]
  "Converts Schema EnumSchema to Malli enum schema.
   Takes the set of valid values and creates [:enum val1 val2 ...]."
  (into [:enum] (:vs schema)))

(s/defn handle-maybe [func schema]
  "Converts Schema Maybe to Malli maybe schema.
   Wraps the inner schema in [:maybe inner-schema]."
  [:maybe (func (:schema schema))])

(s/defn handle-cond-pre [func schema]
  "Converts a conditional Schema (predicate-schema pairs) to a Malli schema.
   Maps each branch through `func` and combines them with `:or` correctly."
  (let [branch (map func (:schemas schema))]
    (into [:or] branch)))

(s/defn handle-conditional [func schema]
  "Converts Schema conditional to Malli or schema.
   Extracts schemas from predicate-schema pairs and combines them with [:or]."
  (combine-branches
   (map (comp func second) (:preds-and-schemas schema))))

(s/defn handle-fn [func]
  "Converts function predicate to Malli function schema.
   Wraps the function in [:fn function]."
  [:fn func])

(s/defn handle-re [re]
  "Converts regex pattern to Malli regex schema.
   Wraps the pattern in [:re pattern]."
  [:re re])

(s/defn handle-set [func schema]
  "Converts Schema set to Malli set schema.
   Returns [:set element-types...] for one or more elements."
  (if (empty? schema)
    [:set]
    (into [:set] (map func schema))))

(s/defn handle-vector [func schema]
  "Converts Schema vector to Malli vector or tuple schema.
   Single element becomes [:vector element-type].
   Multiple elements become [:tuple type1 type2 ...]."
  (cond
    (empty? schema) [:vector]
    (= 1 (count schema)) [:vector (func (first schema))]
    :else (into [:tuple] (map func schema))))

(s/defn handle-map-of [func schema]
  "Converts Schema map-of to Malli map-of schema.
   Takes first key-value pair as types: [:map-of key-type value-type].
   Empty map returns [:map-of]."
  (if (empty? schema)
    [:map-of]
    (let [[k v] (first schema)]
      [:map-of (func k) (func v)])))

(s/defn handle-map [func schema]
  "Converts Schema map to Malli map schema.
   Transforms {key schema} to [:map [key malli-schema] ...]."
  (into [:map]
        (map (fn [[k v]] [k (func v)])
             schema)))