(ns schemallic.converter.handlers
  (:require
   [schema.core :as s]
   [schemallic.transform.malli :refer [branches->malli]]
   [schemallic.types.malli :refer [MalliObject]]
   [schemallic.types.schema :refer [SchemaConverterFn SchemaObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core
    ConditionalSchema
    CondPre
    Constrained
    EnumSchema
    EqSchema
    Maybe
    Predicate]))

(s/defn handle-pred :- MalliObject
  "Converts Schema predicate to Malli :fn schema.
  (s/pred pos?) -> [:fn pos?]"
  [pred :- Predicate]
  [:fn (:p? pred)])

(s/defn handle-constrained :- MalliObject
  "Converts Schema constrained to Malli :and schema.
   (s/constrained s/Int pos? even?) -> [:and :int pos? even?]"
  [schema  :- Constrained
   conv-fn :- SchemaConverterFn]
  (let [base-schema      (.-schema schema)
        post-cond        (.-postcondition schema)
        converted-schema (conv-fn base-schema)]
    (if (and (vector? converted-schema) (= :map (first converted-schema)))
      [:and (into [:map {:closed true}] (rest converted-schema)) [:fn post-cond]]
      [:and converted-schema [:fn post-cond]])))

(s/defn handle-eq :- MalliObject
  "Converts Schema EqSchema to Malli equality or conv-fntion schema.
   conv-fntions become [:fn conv-fntion], literals become [:= literal]."
  [schema :- EqSchema]
  (let [v (:v schema)]
    (cond
      (fn? v)   [:fn v]
      (coll? v) [:fn #(= % v)]
      (nil? v)  [:nil]
      :else     [:= v])))

(s/defn handle-enum :- MalliObject
  "Converts Schema EnumSchema to Malli enum schema.
   Takes the set of valid values and creates [:enum val1 val2 ...]."
  [schema :- EnumSchema]
  (into [:enum] (:vs schema)))

(s/defn handle-maybe :- MalliObject
  "Converts Schema Maybe to Malli maybe schema.
   Wraps the inner schema in [:maybe inner-schema]."
  [schema :- Maybe
   conv-fn   :- SchemaConverterFn]
  [:maybe (conv-fn (:schema schema))])

(s/defn handle-cond-pre :- MalliObject
  "Converts a conditional Schema (predicate-schema pairs) to a Malli schema.
   Maps each branch through `conv-fn` and combines them with `:or` correctly."
  [schema  :- CondPre
   conv-fn :- SchemaConverterFn]
  (let [branch (map conv-fn (:schemas schema))]
    (into [:or] branch)))

(s/defn handle-conditional :- MalliObject
  "Converts Schema conditional to Malli or schema.
   Extracts schemas from predicate-schema pairs and combines them with [:or]."
  [schema  :- ConditionalSchema
   conv-fn :- SchemaConverterFn]
  (branches->malli
   (map (comp conv-fn second) (:preds-and-schemas schema))))

(s/defn handle-fn :- MalliObject
  "Converts conv-fntion predicate to Malli conv-fntion schema.
   Wraps the conv-fntion in [:fn conv-fntion]."
  [conv-fn :- SchemaConverterFn]
  [:fn conv-fn])

(s/defn handle-re :- MalliObject
  "Converts regex pattern to Malli regex schema.
   Wraps the pattern in [:re pattern]."
  [re :- Pattern]
  [:re re])

(s/defn handle-set :- MalliObject
  "Converts Schema set to Malli set schema.
   Returns [:set element-types...] for one or more elements."
  [schema  :- SchemaObject
   conv-fn :- SchemaConverterFn]
  (if (empty? schema)
    [:set]
    (into [:set] (map conv-fn schema))))

(s/defn handle-vector :- MalliObject
  "Converts Schema vector to Malli vector or tuple schema.
   Single element becomes [:vector element-type].
   Multiple elements become [:tuple type1 type2 ...]."
  [schema  :- SchemaObject
   conv-fn :- SchemaConverterFn]
  (cond
    (empty? schema)      [:vector]
    (= 1 (count schema)) [:vector (conv-fn (first schema))]
    :else (into [:tuple] (map conv-fn schema))))

(s/defn handle-map-of :- MalliObject
  "Converts Schema map-of to Malli map-of schema.
   Takes first key-value pair as types: [:map-of key-type value-type].
   Empty map returns [:map-of]."
  [schema  :- SchemaObject
   conv-fn :- SchemaConverterFn]
  (if-let [[k v] (first schema)]
    [:map-of (conv-fn k) (conv-fn v)]
    [:map-of]))

(s/defn handle-map
  "Converts Schema map to Malli map schema.
   Transforms {key schema} to [:map [key malli-schema] ...],
   while properly dealing with optional keys"
  [schema  :- SchemaObject
   conv-fn :- SchemaConverterFn]
  (let [entries
        (mapv (fn [[k v]]
                (if-let [optk (when (s/optional-key? k) (:k k))]
                  [optk {:optional true} (conv-fn v)]
                  [k (conv-fn v)]))
              schema)]
    (into [:map] entries)))