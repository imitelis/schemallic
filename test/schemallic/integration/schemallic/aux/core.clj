(ns schemallic.integration.schemallic.aux.core
  (:require
   [clojure.string :as str]
   [clojure.walk :as walk]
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
      (str/replace #"([a-z])([A-Z])" "$1-$2")
      (str/replace #"([A-Z]+)([A-Z][a-z])" "$1-$2")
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
  "Eval with *ns* pinned to this namespace -- under `lein test` the ambient
   *ns* at assertion time may not carry this ns's aliases/refers."
  [form]
  (binding [*ns* (find-ns 'schemallic.integration.schemallic.core.fn-macro-test)]
    (eval form)))
