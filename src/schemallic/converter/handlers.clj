(ns schemallic.converter.handlers
  (:require
   [schema.core :as s]
   [schemallic.transformers.malli :refer [branches->malli]]))

(s/defn handle-pred
  "Converts Schema predicate to Malli :fn schema.
  (s/pred pos?) → [:fn pos?]"
  [pred]
  [:fn (:p? pred)])

(s/defn handle-constrained
  "Converts Schema constrained to Malli :and schema.
   (s/constrained s/Int pos? even?) → [:and :int pos? even?]"
  [func ^schema.core.Constrained schema]
  (let [base-schema (.-schema schema)
        post-cond   (.-postcondition schema)
        converted-schema (func base-schema)]
    (if (and (vector? converted-schema) (= :map (first converted-schema)))
      [:and (into [:map {:closed true}] (rest converted-schema)) [:fn post-cond]]
      [:and converted-schema [:fn post-cond]])))

(s/defn handle-eq
  "Converts Schema EqSchema to Malli equality or function schema.
   Functions become [:fn function], literals become [:= literal]."
  [schema]
  (let [v (:v schema)]
    (cond
      (fn? v) [:fn v]
      (coll? v) [:fn #(= % v)]
      (nil? v) [:nil]
      :else [:= v])))

(s/defn handle-enum
  "Converts Schema EnumSchema to Malli enum schema.
   Takes the set of valid values and creates [:enum val1 val2 ...]."
  [schema]
  (into [:enum] (:vs schema)))

(s/defn handle-maybe
  "Converts Schema Maybe to Malli maybe schema.
   Wraps the inner schema in [:maybe inner-schema]."
  [func schema]
  [:maybe (func (:schema schema))])

(s/defn handle-cond-pre
  "Converts a conditional Schema (predicate-schema pairs) to a Malli schema.
   Maps each branch through `func` and combines them with `:or` correctly."
  [func schema]
  (let [branch (map func (:schemas schema))]
    (into [:or] branch)))

(s/defn handle-conditional
  "Converts Schema conditional to Malli or schema.
   Extracts schemas from predicate-schema pairs and combines them with [:or]."
  [func schema]
  (branches->malli
   (map (comp func second) (:preds-and-schemas schema))))

(s/defn handle-fn
  "Converts function predicate to Malli function schema.
   Wraps the function in [:fn function]."
  [func]
  [:fn func])

(s/defn handle-re
  "Converts regex pattern to Malli regex schema.
   Wraps the pattern in [:re pattern]."
  [re]
  [:re re])

(s/defn handle-set
  "Converts Schema set to Malli set schema.
   Returns [:set element-types...] for one or more elements."
  [func schema]
  (if (empty? schema)
    [:set]
    (into [:set] (map func schema))))

(s/defn handle-vector
  "Converts Schema vector to Malli vector or tuple schema.
   Single element becomes [:vector element-type].
   Multiple elements become [:tuple type1 type2 ...]."
  [func schema]
  (cond
    (empty? schema) [:vector]
    (= 1 (count schema)) [:vector (func (first schema))]
    :else (into [:tuple] (map func schema))))

(s/defn handle-map-of
  "Converts Schema map-of to Malli map-of schema.
   Takes first key-value pair as types: [:map-of key-type value-type].
   Empty map returns [:map-of]."
  [func schema]
  (if (empty? schema)
    [:map-of]
    (let [[k v] (first schema)]
      [:map-of (func k) (func v)])))

(s/defn handle-map
  "Converts Schema map to Malli map schema.
   Transforms {key schema} to [:map [key malli-schema] ...]."
  [func schema]
  (into [:map]
        (map (fn [[k v]] [k (func v)])
             schema)))