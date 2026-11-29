(ns ^:no-doc schemallic.internals.def-macro.detect
  "Def-macro shape detection: predicates over raw `def` argument lists.

   Each predicate answers whether the raw args match one supported
   `(def ...)` shape, keeping classification out of `parse-def-args`."
  (:require
   [schema.core :as s]))

(s/defn validated-var-form? :- s/Bool
  "Check if args represent `(def name :- schema value)`."
  [args :- [s/Any]]
  (and (= 4 (count args))
       (= ':- (second args))))

(s/defn validated-var-with-trailing-docstring? :- s/Bool
  "Check if args represent `(def name :- schema \"docstring\" value)`."
  [args :- [s/Any]]
  (and (= 5 (count args))
       (= ':- (second args))
       (string? (nth args 3))))

(s/defn schema-def-form? :- s/Bool
  "Check if args represent a schema definition form: `(def name schema)`."
  [args :- [s/Any]]
  (= 2 (count args)))

(s/defn validated-var-with-docstring? :- s/Bool
  "Check if args represent `(def name \"docstring\" :- schema value)`."
  [args :- [s/Any]]
  (and (= 5 (count args))
       (string? (second args))
       (= ':- (nth args 2))))

(s/defn with-meta-call? :- s/Bool
  "Check if form is a `(with-meta ...)` call."
  [form :- s/Any]
  (and (seq? form) (= 'with-meta (first form))))

"These two predicates are mutually exclusive and together cover every
 `(def name \"docstring\" X)` form. If the third argument is a map, vector,
 set, or `(with-meta ...)` call we treat it as a schema definition;
 anything else is a regular variable."

(s/defn regular-def-with-docstring? :- s/Bool
  "Check if args represent a regular def with docstring: `(def name \"docstring\" value)`."
  [args :- [s/Any]]
  (and (= 3 (count args))
       (string? (second args))
       (not (or (map? (nth args 2))
                (vector? (nth args 2))
                (set? (nth args 2))
                (with-meta-call? (nth args 2))))))

(s/defn schema-def-with-docstring? :- s/Bool
  "Check if args represent a schema definition with docstring:
   `(def name \"docstring\" schema)` or `(def name \"docstring\" (with-meta schema meta))`."
  [args :- [s/Any]]
  (and (= 3 (count args))
       (string? (second args))
       (or (map? (nth args 2))
           (vector? (nth args 2))
           (set? (nth args 2))
           (with-meta-call? (nth args 2)))))
