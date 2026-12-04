(ns schemallic.integration.schemallic.aux.core
  (:require
   [clojure.string :as str]
   [clojure.test :refer [is testing]]
   [clojure.walk :as walk]
   [malli.core :as mc]
   [schemallic.malli :as m]
   [schemallic.converter.protocol :as p]
   [schemallic.internals.fn-schema.build :refer [build-fn-schema]])
  (:import
   [clojure.lang ArityException ExceptionInfo]))

(defn map-schema? [schema]
  (and (vector? schema) (= (first schema) :map)))

(defn closed? [schema]
  (when (map-schema? schema)
    (let [opts (second schema)]
      (boolean (and (map? opts) (:closed opts))))))

(defn force-closed [schema]
  (if (map-schema? schema)
    (let [opts (if (map? (second schema)) (second schema) {})
          entries (if (map? (second schema)) (drop 2 schema) (drop 1 schema))]
      (into [:map (assoc opts :closed true)] entries))
    schema))

(defn force-open [schema]
  (if (and (map-schema? schema) (map? (second schema)))
    (let [opts (dissoc (second schema) :closed)
          entries (drop 2 schema)]
      (into (if (empty? opts) [:map] [:map opts]) entries))
    schema))

(defn label->sym
  "Convert CamelCase label to kebab-case symbol."
  [label]
  (-> label
      (str/replace #"([a-z0-9])([A-Z])" "$1-$2")
      (str/replace #"([A-Z]+)([A-Z][a-z])" "$1-$2")
      (str/replace #"([a-zA-Z])([0-9])" "$1-$2")
      str/lower-case
      symbol))

(defn apply-input
  [f input]
  (if (vector? input)
    (apply f input)
    (f input)))

(defn rejects-input?
  [f invalid-input]
  (try
    (apply-input f invalid-input)
    false
    (catch ExceptionInfo _ true)
    (catch ArityException _ true)
    (catch ClassCastException _ true)))

(defn resolve-convert-forms
  [form]
  (walk/postwalk
   (fn [x]
     (if (and (seq? x)
              (= 'schemallic.converter.protocol/convert (first x)))
       (p/convert (second x))
       x))
   form))

(defn build-malli-schema
  [schema-core]
  (let [schema-form (if (vector? schema-core)
                      (let [arities (mapv (fn [fs]
                                            (let [output (:output-schema fs)
                                                  inputs (mapv :schema (first (:input-schemas fs)))]
                                              (build-fn-schema output inputs)))
                                          schema-core)]
                        (into [:or] arities))
                      (let [output (:output-schema schema-core)
                            inputs (mapv :schema (first (:input-schemas schema-core)))]
                        (build-fn-schema output inputs)))]
    (resolve-convert-forms schema-form)))

(defn eval-in-test
  "Eval with *ns* pinned to the caller-supplied test namespace."
  [ns-sym form]
  (binding [*ns* (find-ns ns-sym)]
    (eval form)))

(def pos-int-type
  (mc/-simple-schema {:type :pos-int :pred pos-int?}))

(def custom-registry
  (m/composite-registry
   {:pos-int pos-int-type}
   m/default-registry))

(defn check-fn-schema
  [[label schema expected valid-fn valid-input expected-output invalid-non-fn invalid-input]]
  (testing label
    (testing "expands to the expected Malli form"
      (is (= expected (mc/form schema))
          (str label " should expand to " (pr-str expected))))
    (testing "is a valid Malli schema"
      (is (= expected (mc/form (mc/schema schema {:registry m/default-registry})))
          (str label " should compile to " (pr-str expected))))
    (testing "accepts the valid function"
      (is (mc/validate schema valid-fn {:registry m/default-registry})
          (str label " function should pass its => schema")))
    (testing "valid input produces expected output"
      (is (= expected-output (apply-input valid-fn valid-input))
          (str label " output mismatch")))
    (testing "rejects non-functions"
      (is (not (mc/validate schema invalid-non-fn {:registry m/default-registry}))
          (str label " should reject " (pr-str invalid-non-fn))))
    (testing "rejects invalid input"
      (is (rejects-input? valid-fn invalid-input)
          (str label " should reject input " (pr-str invalid-input))))))
