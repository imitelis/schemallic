(ns schemallic.converter.handlers
  (:require
   [schema.core :as s]
   [schemallic.transforms.malli :refer [branches->malli entry->malli]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [ConverterFn SObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core ConditionalSchema CondPre Constrained
    EnumSchema EqSchema Maybe Predicate]))

(s/defn handle-pred* :- MObject
  "Converts Schema predicate to Malli :fn schema.
  (s/pred pos?) -> [:fn pos?]"
  [s :- Predicate]
  [:fn (:p? s)])

(s/defn handle-constrained* :- MObject
  "Converts Schema constrained to Malli :and schema.
   (s/constrained s/Int pos? even?) -> [:and :int pos? even?]"
  [s  :- Constrained
   conv-fn :- ConverterFn]
  (let [base-sch  (.-schema s)
        post-cond (.-postcondition s)
        conv-sch  (conv-fn base-sch)]
    (if (and (vector? conv-sch) (= :map (first conv-sch)))
      [:and (into [:map {:closed true}] (rest conv-sch)) [:fn post-cond]]
      [:and conv-sch [:fn post-cond]])))

(s/defn handle-eq* :- MObject
  "Converts Schema EqSchema to Malli equality or conv-fntion schema.
   conv-fntions become [:fn conv-fntion], literals become [:= literal]."
  [s :- EqSchema]
  (let [v (:v s)]
    (cond
      (fn? v)   [:fn v]
      (coll? v) [:fn #(= % v)]
      (nil? v)  [:nil]
      :else     [:= v])))

(s/defn handle-enum* :- MObject
  "Converts Schema EnumSchema to Malli enum schema.
   Takes the set of valid values and creates [:enum val1 val2 ...]."
  [s :- EnumSchema]
  (into [:enum] (:vs s)))

(s/defn handle-maybe* :- MObject
  "Converts Schema Maybe to Malli maybe schema.
   Wraps the inner schema in [:maybe inner-schema]."
  [s  :- Maybe
   conv-fn :- ConverterFn]
  [:maybe (conv-fn (:schema s))])

(s/defn handle-cond-pre* :- MObject
  "Converts a conditional Schema (predicate-schema pairs) to a Malli schema.
   Maps each branch through `conv-fn` and combines them with `:or` correctly."
  [s  :- CondPre
   conv-fn :- ConverterFn]
  (let [branch (map conv-fn (:schemas s))]
    (into [:or] branch)))

(s/defn handle-conditional* :- MObject
  "Converts Schema conditional to Malli or schema.
   Extracts schemas from predicate-schema pairs and combines them with [:or]."
  [s  :- ConditionalSchema
   conv-fn :- ConverterFn]
  (branches->malli
   (map (comp conv-fn second) (:preds-and-schemas s))))

(s/defn handle-fn* :- MObject
  "Converts conv-fntion predicate to Malli conv-fntion schema.
   Wraps the conv-fntion in [:fn conv-fntion]."
  [conv-fn :- ConverterFn]
  [:fn conv-fn])

(s/defn handle-re* :- MObject
  "Converts regex pattern to Malli regex schema.
   Wraps the pattern in [:re pattern]."
  [re :- Pattern]
  [:re re])

(s/defn handle-set* :- MObject
  "Converts Schema set to Malli set schema.
   Returns [:set element-types...] for one or more elements."
  [s  :- SObject
   conv-fn :- ConverterFn]
  (if (empty? s)
    [:set]
    (into [:set] (map conv-fn s))))

(s/defn handle-vector* :- MObject
  "Converts Schema vector to Malli vector or tuple schema.
   Single element becomes [:vector element-type].
   Multiple elements become [:tuple type1 type2 ...]."
  [s  :- SObject
   conv-fn :- ConverterFn]
  (cond
    (empty? s)         [:vector]
    (= 1 (count s))    [:vector (conv-fn (first s))]
    :else (into [:tuple] (map conv-fn s))))

(s/defn handle-map-of* :- MObject
  "Converts Schema map-of to Malli map-of schema.
   Takes first key-value pair as types: [:map-of key-type value-type].
   Empty map returns [:map-of]."
  [s  :- SObject
   conv-fn :- ConverterFn]
  (if-let [[k v] (first s)]
    [:map-of (conv-fn k) (conv-fn v)]
    [:map-of]))

(s/defn handle-meta* :- MObject
  "Apply schema-level ^{} metadata as Malli :map properties.
   Wraps a bare [:map entries...] form with properties like
   {:closed true}, :title, :doc etc. that were on the original schema map.

   This is a post-processing step — call after handle-map*."
  [s :- SObject
   malli-form :- MObject]
  (let [metadata (meta s)
        props (cond-> (dissoc metadata :schemallic/entry-meta)
                (:open metadata) (-> (dissoc :open) (assoc :closed false)))]
    (if (seq props)
      (let [has-opts? (map? (second malli-form))
            sch-opts (if has-opts? (second malli-form) {})
            flds (if has-opts? (drop 2 malli-form) (drop 1 malli-form))]
        (into [:map (merge sch-opts props)] flds))
      malli-form)))

(s/defn handle-map*
  "Convert Schema map entries to a bare [:map entries...] form.
   Entry-level ^{} metadata is handled via entry->malli.

   Does NOT apply schema-level ^{} metadata as :map properties —
   call handle-meta* as a post-processing step for that.
   Entry-level ^{} on non-IObj values (like s/Str resolving to a Java Class)
   must be extracted at macro time via :schemallic/entry-meta."
  [s  :- SObject
   conv-fn :- ConverterFn]
  (let [entry-meta (:schemallic/entry-meta (meta s))
        entries (mapv #(entry->malli % conv-fn entry-meta) s)]
    (into [:map] entries)))
