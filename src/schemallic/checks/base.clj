(ns ^:no-doc schemallic.checks.base
  "Predicates over raw values and forms.

   Decides what counts as a literal EDN value or collection (atomic-value?,
   literal-value?, literal-collection?) and what counts as a destructuring
   form, guiding how transforms convert schema entries and literals."
  (:require
   [schema.core :as s]
   [schemallic.checks.schema :refer [raw-function?]]
   [schemallic.transforms.schema :refer [sym->keyword]]))

;; Forward declaration for recursive calls
(declare literal-collection?)

(s/defn destructuring-form? :- s/Bool
  "True if form is a Clojure destructuring form (map or vector).
   Used to detect typed destructured args like {:keys [a] :as m} :- Schema
   or [x y] :- Schema in defn arg vectors."
  [form :- s/Any]
  (or (map? form) (vector? form)))

(s/defn destructuring-binding-name :- (s/maybe s/Any)
  "Find the local binding name associated with a schema key in a destructuring map."
  [ds-form :- s/Any
   schema-key :- s/Keyword]
  (when (map? ds-form)
    (let [keys-match (when-let [ks (:keys ds-form)]
                       (first (filter #(= (keyword %) schema-key) ks)))
          strs-match (when-let [ss (:strs ds-form)]
                       (first (filter #(= (keyword (name %)) schema-key) ss)))
          syms-match (when-let [ss (:syms ds-form)]
                       (first (filter #(= (keyword (name %)) schema-key) ss)))
          explicit-match (some (fn [[bk sv]]
                                 (when (and (not (keyword? bk))
                                            (= (sym->keyword sv) schema-key))
                                   bk))
                               (dissoc ds-form :keys :strs :syms :or :as :when :while))]
      (or keys-match strs-match syms-match explicit-match))))

(s/defn atomic-value? :- s/Bool
  "Returns true if value is an atomic EDN value.
   
   Atomic values include:
   - primitive types: string, number, boolean
   - Clojure identifiers: keyword, symbol
   - other EDN atomic types: UUID, instants or nil
   
   Returns false for anything else."
  [v :- s/Any]
  (or (nil? v)
      (boolean? v)
      (string? v)
      (number? v)
      (keyword? v)
      (symbol? v)
      (uuid? v)
      (inst? v)))

(s/defn literal-value? :- s/Bool
  "Check if a value is a literal EDN value (string, number, boolean, keyword, symbol, nil)
   or a nested literal collection. Rejects anything that is a Schema object."
  [v :- s/Any]
  (and (not (s/Schema v))
       (not (raw-function? v))
       (or (atomic-value? v)
           (and (coll? v) (literal-collection? v)))))

(s/defn literal-collection? :- s/Bool
  "Check if a collection contains only literal EDN values, no Schema objects.
   Allows nested literal collections. Used to determine if collections should
   be converted to equality predicates."
  [coll :- s/Any]
  (every? literal-value? (if (map? coll) (vals coll) coll)))

