(ns ^:no-doc schemallic.transforms.schema
  "schema.core type and destructuring conversion helpers.

   Maps primitive schema.core types to Malli (primitive->type,
   schema->malli-key), resolves schema types to Malli forms
   (schema->malli-form), and extracts binding-name to schema-key mappings
   (binding->schema-key, sym->keyword) for typed defn arguments."
  (:require
   [schema.core :as s]
   [schemallic.checks.schema :refer [schema-primitive?]]
   [schemallic.types.schema :refer [SLiteralMap SObject SPrimEnum ValidRes]])
  (:import
   [clojure.lang ISeq]))

(s/defn sym->keyword :- s/Any
  "Convert a symbol/string/keyword to keyword for schema key matching."
  [x :- s/Any]
  (cond (keyword? x) x
        (symbol? x) (keyword x)
        (string? x) (keyword x)
        :else x))

(s/defn binding->schema-key :- (s/maybe {s/Str s/Any})
  "Extracts the mapping from destructuring binding names to schema keys.
   Returns a map of binding-name → schema-key.
   For :keys: name → :name
   For :syms: syms-name → 'name
   For :strs: name → \"name\"
   For explicit bindings: {sym key} → sym → key"
  [destructuring-form :- s/Any]
  (when (map? destructuring-form)
    (let [;; :keys [a b c] → {a :a, b :b, c :c}
          keys-map (when-let [ks (:keys destructuring-form)]
                     (into {} (map (fn [k] [(name k) (keyword k)]) ks)))
          ;; :strs [a b c] → {a "a", b "b", c "c"}
          strs-map (when-let [ss (:strs destructuring-form)]
                     (into {} (map (fn [s] [(name s) (name s)]) ss)))
          ;; :syms [a b c] → {a 'a, b 'b, c 'c}
          syms-map (when-let [ss (:syms destructuring-form)]
                     (into {} (map (fn [s] [(name s) s]) ss)))
          ;; explicit bindings: {x :foo} → {"x" :foo}
          explicit-bindings (into {}
                                  (filter (fn [[k _]] (not (keyword? k)))
                                          (dissoc destructuring-form :keys :strs :syms :or :as :when :while)))]
      (merge keys-map strs-map syms-map explicit-bindings))))

(s/defn primitive->type :- ValidRes
  "Maps schema.core primitive types to Malli schemas.
     
   Converts schema.core types like s/Int or s/Str to [:int] [:string] etc.
   Returns nil for unrecognized schema types.
   
   Notes: 
    - s/Num maps to [:number], a custom Malli type registered in the mutable
      registry. It accepts any Clojure number (int, ratio, BigDecimal, etc.),
      matching schema.core's `number?` semantics -- Malli's built-in :float
      and :double both reject non-float values.
    - s/Inst maps to [:inst], a custom Malli type registered in the mutable registry.
    - s/eq is a marker keyword in schema.core, so we return :eq to indicate equality checks."
  [s :- SPrimEnum]
  (cond
    (= s s/Str)     [:string]
    (= s s/Int)     [:int]
    (= s s/Num)     [:number]
    (= s s/Bool)    [:boolean]
    (= s s/Keyword) [:keyword]
    (= s s/Symbol)  [:symbol]
    (= s s/Uuid)    [:uuid]
    (= s s/Inst)    [:inst]
    (= s s/eq)      :eq
    (= s s/Any)     [:any]
    :else           nil))

(s/defn schema->malli-key :- (s/maybe s/Keyword)
  "Convert a resolved Prismatic Schema type to a Malli keyword at macro time.
   Returns a keyword like :int, :string, :boolean, etc.
   Returns nil for non-primitive types."
  [schema-type :- SObject]
  (when (schema-primitive? schema-type)
    (first (primitive->type schema-type))))

(s/defn schema->malli-form :- (s/cond-pre s/Symbol s/Keyword ISeq)
  "Converts a schema type to a Malli schema if it isn't already one.
   If schema is a Malli vector form (starts with :map, :vector, etc.), returns it unchanged.
   Otherwise wraps in schemallic.converter.protocol/convert since it handles both
   Schema.core objects and Malli forms correctly."
  [schema-type :- SLiteralMap]
  (if (and (vector? schema-type)
           (keyword? (first schema-type)))
    ;; Already a Malli form (possibly with embedded convert calls)
    schema-type
    `(schemallic.converter.protocol/convert ~schema-type)))
