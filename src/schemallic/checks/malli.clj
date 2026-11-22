(ns ^:no-doc schemallic.checks.malli
  "Predicates over Malli schema forms.

   Answers whether something is a Malli schema/symbol, valid, closed, or a
   string base, and whether it embeds functions or :fn/:schema nodes (making
   it uncomparable at macro time). malli-subtype? reaches into transforms/malli
   lazily via requiring-resolve to avoid a compile-time require cycle."
  (:require
   [clojure.string :as str]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn malli-schema? :- s/Bool
  "True if the value is already a Malli schema (vector starting with a keyword)."
  [m :- MObject]
  (and (vector? m)
       (keyword? (first m))))

(s/defn malli-symbol? :- s/Bool
  "Returns true if the symbol is likely a Malli schema reference (prefixed with m/ or containing \"malli\")."
  [sym :- s/Symbol]
  (and (symbol? sym)
       (let [s-name (str sym)]
         (or (str/starts-with? s-name "m/")
             (str/includes? s-name "malli")))))

(s/defn malli-valid? :- s/Bool
  "Checks if the given schema is a valid Malli schema by attempting 
   to create a validator."
  [s :- MObject]
  (try
    (m/validator s)
    true
    (catch Exception _err
      false)))

(s/defn malli-closed? :- s/Bool
  "Determines if a Malli map schema is closed (does not allow extra keys) 
   by checking for the :closed option in the schema definition."
  [s :- MObject]
  (and
   (vector? s)
   (= :map (first s))
   (boolean (get (second s) :closed false))))

(s/defn malli-has-fn? :- s/Bool
  "Recursively checks if a Malli schema contains any function nodes 
   by traversing the schema structure and identifying any elements 
   that are functions."
  [s :- MObject]
  (boolean
   (cond
     (fn? s) true

     (vector? s)
     (some malli-has-fn? (rest s))

     (map? s)
     (some malli-has-fn? (vals s))

     :else
     false)))

(s/defn fn-bearing-form? :- s/Bool
  "True when a Malli form embeds :fn/:schema node keywords anywhere.
   Function identity (:fn) and registry-reference (:schema) nodes make such
   forms uncomparable at macro time, so equality checks must skip them.
   Complements malli-has-fn?, which only catches raw function objects."
  [m :- s/Any]
  (boolean
   (some #(and (keyword? %) (contains? #{:fn :schema} %))
         (tree-seq coll? seq m))))

(s/defn value-matches-collection-kind? :- s/Bool
  "True when v has the literal shape required by a registered Malli collection kind.
   Unknown kinds default to map-like values."
  [kind :- s/Any
   v :- s/Any]
  ((case kind
     :vector vector?
     :set set?
     map?)
   v))

(s/defn comparable-form? :- s/Bool
  "True when a Malli form is comparable at macro time: it embeds neither
   :fn/:schema node keywords nor raw function objects."
  [m :- s/Any]
  (not (or (fn-bearing-form? m) (malli-has-fn? m))))

(s/defn malli-subtype? :- s/Bool
  "True when a value conforming to the Malli form `sub` also conforms to
   `sup`. Handles exact equality plus schema.core's primitive widening:
   s/Int is-a s/Num, and everything is-a s/Any.
   Uses requiring-resolve to reach transforms/malli's form->primitive
   lazily, since checks/malli cannot require transforms/malli (transforms
   depend on this namespace, so a compile-time require would cycle)."
  [sub :- s/Any
   sup :- s/Any]
  (let [form->primitive (requiring-resolve 'schemallic.transforms.malli/form->primitive)
        sub (form->primitive sub)
        sup (form->primitive sup)]
    (or (= sub sup)
        (= sup :any)
        (and (= sub :int) (= sup :number)))))

(s/defn string-base? :- s/Bool
  "Returns true if the Malli base schema represents a string type.
   Checks for bare :string keyword or [:string ...] vector form."
  [base :- s/Any]
  (or (= base :string)
      (and (vector? base) (= (first base) :string))))

(s/defn both-maps? :- s/Bool
  "Returns true if both a and b are Malli [:map ...] schemas."
  [a :- s/Any
   b :- s/Any]
  (and (sequential? a) (sequential? b)
       (= :map (first a)) (= :map (first b))))
