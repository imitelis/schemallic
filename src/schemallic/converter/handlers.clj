(ns ^:no-doc schemallic.converter.handlers
  "Per-shape conversion handlers for the s->m multimethod.

   One handle-* fn per schema.core shape (predicate, eq, enum, either, both,
   maybe, cond-pre, conditional, constrained, fn, recursive, re, set, vector,
   map-of, map). *recursive-schemas* tracks in-progress registry keys so
   s/recursive self-references emit [:ref key] instead of recursing forever."
(:require
    [schema.core :as s]
    [schemallic.error.conversion :refer [*conversion-stage* with-conversion-context]]
    [schemallic.error.core :refer [raise]]
    [schemallic.transforms.malli :refer [branches->malli entry->malli
                                         primitives->malli var->key]]
    [schemallic.transforms.props :refer [merge-type-props]]
    [schemallic.types.malli :refer [MObject]]
    [schemallic.types.schema :refer [ConverterFn SObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core Both ConditionalSchema CondPre Constrained
    Either EnumSchema EqSchema FnSchema Maybe Predicate Recursive]))

(def ^:private ^:dynamic *recursive-schemas*
  "Set of var-derived registry keys currently being converted. Guards against
   infinite recursion when a schema references itself via s/recursive: the
   first occurrence emits the [:schema {:registry ...} key] wrapper while
   self-references inside its body emit [:ref key]."
  #{})

;; Primitive handlers

(s/defn handle-pred* :- MObject
  "Converts Schema predicate to Malli :fn schema.
  (s/pred pos?) -> [:fn pos?]"
  [s :- Predicate]
  [:fn (:p? s)])

(s/defn handle-eq* :- MObject
  "Converts Schema EqSchema to Malli equality or schema.
   Functions become [:fn fn], literals become [:= literal].
   Wrapping [:fn #(= % v)] in Malli gives us deep equality for maps/vectors/sets."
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

;; Composition handlers

(s/defn handle-either* :- MObject
  "Converts deprecated Schema Either to Malli :or schema.
   (s/either s/Str s/Int) -> [:or :string :int]"
  [s  :- Either
   f :- ConverterFn]
  (with-conversion-context :either
    (binding [*conversion-stage* :handler]
      (into [:or] (map-indexed
                   (fn [i sch] (with-conversion-context i (f sch)))
                   (:schemas s))))))

(s/defn handle-both* :- MObject
  "Converts deprecated Schema Both to Malli :and schema.
   (s/both s/Str (s/pred pos?)) -> [:and :string [:fn pos?]]"
  [s  :- Both
   f :- ConverterFn]
  (with-conversion-context :both
    (binding [*conversion-stage* :handler]
      (into [:and] (map-indexed
                    (fn [i sch] (with-conversion-context i (f sch)))
                    (:schemas s))))))

(s/defn handle-maybe* :- MObject
  "Converts Schema Maybe to Malli maybe schema.
   Wraps the inner schema in [:maybe inner-schema]."
  [s  :- Maybe
   f :- ConverterFn]
  (with-conversion-context :maybe
    (binding [*conversion-stage* :handler]
      [:maybe (with-conversion-context :schema (f (:schema s)))])))

(s/defn handle-cond-pre* :- MObject
  "Converts a conditional Schema (predicate-schema pairs) to a Malli schema.
    Wraps each branch in [:and [:fn pred] schema] — the pred is a type
    discriminator and the schema validates structure. Both must pass.
    :schemas is [pred1 schema1 pred2 schema2 ...]."
  [s  :- CondPre
   f :- ConverterFn]
  (with-conversion-context :cond-pre
    (binding [*conversion-stage* :handler]
      (let [pairs (partition 2 (:schemas s))
            branches (mapv (fn [[pred schema]]
                             (with-conversion-context :branch
                               [:and [:fn pred] (with-conversion-context :schema (f schema))]))
                           pairs)]
        (into [:or] branches)))))

(s/defn handle-conditional* :- MObject
  "Converts Schema conditional to Malli or schema.
   Wraps each branch in [:and [:fn pred] schema] — the pred is a type
   discriminator and the schema validates structure. Both must pass."
  [s  :- ConditionalSchema
   f :- ConverterFn]
  (with-conversion-context :conditional
    (binding [*conversion-stage* :handler]
      (branches->malli
       (mapv (fn [[pred schema]]
               (with-conversion-context :branch
                 [:and [:fn pred] (with-conversion-context :schema (f schema))]))
             (:preds-and-schemas s))))))

(s/defn handle-constrained* :- MObject
  "Converts Schema constrained to Malli :and schema.
   (s/constrained s/Int pos? even?) -> [:and :int pos? even?]"
  [s  :- Constrained
   f :- ConverterFn]
  (with-conversion-context :constrained
    (binding [*conversion-stage* :handler]
      (let [base-sch  (.-schema s)
            post-cond (.-postcondition s)
            conv-sch  (with-conversion-context :base (f base-sch))]
        [:and conv-sch [:fn post-cond]]))))

;; Function-schema handlers

(s/defn handle-fn* :- MObject
  "Converts a function predicate to Malli :fn schema.
    Wraps the function in [:fn f]."
  [f :- (s/pred fn?)]
  [:fn f])

(s/defn handle-fn-schema* :- MObject
  "Converts Schema FnSchema to Malli :=> function schema.
   (=> Str Bool) -> [:=> [:cat :string] :boolean]"
  [s :- FnSchema
   f :- ConverterFn]
  (with-conversion-context :fn-schema
    (binding [*conversion-stage* :handler]
      (let [output (with-conversion-context :output (f (:output-schema s)))
            arities (:input-schemas s)
            convert-arity (fn [arity]
                            (with-conversion-context :arity
                              (let [inputs (mapv (fn [arg]
                                                   (with-conversion-context :arg (f (:schema arg))))
                                                 arity)]
                                [:=> (into [:cat] inputs) output])))]
        (if (= 1 (count arities))
          (convert-arity (first arities))
          (into [:or] (mapv convert-arity arities)))))))

(s/defn handle-fn-schema-vector* :- MObject
  "Converts a vector of Schema FnSchema to Malli :or of :=> schemas.
   [(=> Str Str) (=> Str Str Str)] -> [:or [:=> [:cat :string] :string] [:=> [:cat :string :string] :string]]"
  [v :- [FnSchema]
   f :- ConverterFn]
  (with-conversion-context :fn-schema-vector
    (binding [*conversion-stage* :handler]
      (into [:or] (mapv (fn [fn-schema i]
                          (with-conversion-context i
                            (handle-fn-schema* fn-schema f)))
                        v
                        (range))))))

;; Recursive handler

(s/defn handle-recursive* :- MObject
  "Converts Schema Recursive to a self-contained Malli :schema form with a
   :registry and a :ref root, so recursive references resolve locally.
   The first occurrence of a recursive var wraps its converted body in
   [:schema {:registry {ref-key body}} ref-key]; self-references inside the
   body (converted while ref-key is on the *recursive-schemas* stack) become
   [:ref ref-key].

   (s/def Tree {:value s/Int :children [(s/recursive #'Tree)]}) ->
   [:schema {:registry {:ns/Tree [:map {:closed true} [:value :int]
                                 [:children [:vector [:ref :ns/Tree]]]]}} :ns/Tree]"
  [s  :- Recursive
   f :- ConverterFn]
  (with-conversion-context :recursive
    (binding [*conversion-stage* :handler]
      (let [v (:derefable s)]
        (when-not (var? v)
          (raise :converter/recursive-not-var
                 (str "s/recursive must reference a Var (e.g. #'Tree) to "
                      "build a self-contained Malli :schema registry; got: "
                      (pr-str v))
                 {:value v :type (type v)}))
        (let [ref-key (var->key v)]
          (if (contains? *recursive-schemas* ref-key)
            [:ref ref-key]
            (binding [*recursive-schemas* (conj *recursive-schemas* ref-key)]
              (let [body (primitives->malli (with-conversion-context :body (f (deref v))))]
                [:schema {:registry {ref-key body}} ref-key]))))))))

;; Collection handlers

(s/defn handle-re* :- MObject
  "Converts regex pattern to Malli regex schema.
   Wraps the pattern in [:re pattern]."
  [re :- Pattern]
  (with-conversion-context :re
    (binding [*conversion-stage* :handler]
      [:re re])))

(s/defn handle-set* :- MObject
  "Converts Schema set to Malli set schema.
   Returns [:set element-types...] for one or more elements.
   Element-level ^{} captured as :schemallic/element-meta is applied to each
   element via merge-type-props."
  [s  :- SObject
   f :- ConverterFn]
  (with-conversion-context :set
    (binding [*conversion-stage* :handler]
      (let [element-meta (:schemallic/element-meta (meta s))
            convert (fn [element em]
                      (with-conversion-context :element
                        (if (seq em)
                          (merge-type-props (f element) em)
                          (f element))))]
        (if (empty? s)
          [:set]
          (into [:set] (map-indexed (fn [i element] (with-conversion-context i (convert element (get element-meta i)))) s)))))))

(s/defn handle-vector* :- MObject
  "Converts Schema vector to Malli vector or tuple schema.
   Single element becomes [:vector element-type].
   Multiple elements become [:tuple type1 type2 ...].
   Element-level ^{} captured as :schemallic/element-meta is applied to each
   element via merge-type-props."
  [s  :- SObject
   f :- ConverterFn]
  (with-conversion-context :vector
    (binding [*conversion-stage* :handler]
      (let [element-meta (:schemallic/element-meta (meta s))
            convert (fn [element em]
                      (with-conversion-context :element
                        (if (seq em)
                          (merge-type-props (f element) em)
                          (f element))))]
        (cond
          (empty? s)         [:vector]
          (= 1 (count s))    [:vector (with-conversion-context 0 (convert (first s) (get element-meta 0)))]
          :else (into [:tuple] (map-indexed (fn [i element] (with-conversion-context i (convert element (get element-meta i)))) s)))))))

(s/defn handle-map-of* :- MObject
  "Converts Schema map-of to Malli map-of schema.
   Takes first key-value pair as types: [:map-of key-type value-type].
   Empty map returns [:map-of]."
  [s  :- SObject
   f :- ConverterFn]
  (with-conversion-context :map-of
    (binding [*conversion-stage* :handler]
      (if-let [[k v] (first s)]
        [:map-of (with-conversion-context :key (f k)) (with-conversion-context :value (f v))]
        [:map-of]))))

(s/defn handle-map* :- MObject
  "Convert Schema map entries to a bare [:map entries...] form.
   Entry-level ^{} metadata is handled via entry->malli.

   Does NOT apply schema-level ^{} metadata as :map properties --
   call apply-meta as a post-processing step for that.
   Entry-level ^{} on non-IObj values (like s/Str resolving to a Java Class)
   must be extracted at macro time via :schemallic/entry-meta."
  [s  :- SObject
   f :- ConverterFn]
  (with-conversion-context :map
    (binding [*conversion-stage* :handler]
      (let [entry-meta (:schemallic/entry-meta (meta s))
            entries (mapv (fn [entry]
                            (with-conversion-context (first entry)
                              (entry->malli entry f entry-meta)))
                          s)]
        (into [:map {:closed true}] entries)))))
