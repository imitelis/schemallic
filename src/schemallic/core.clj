;; Copyright (c) David Saavedra (imitelis). All rights reserved.
;; The use and distribution terms for this software are covered by the
;; Eclipse Public License 1.0 (https://opensource.org/license/epl-1-0/)
;; which can be found in the file LICENSE at the root of this distribution.
;; By using this software in any fashion, you are agreeing to be bound by
;; the terms of this license.
;; You must not remove this notice, or any other, from this software.

(ns schemallic.core
  "A semantic bridge between schema.core and malli.core.
  
   Schemallic allows you to write schemas using the elegant schema.core syntax
   while seamlessly integrating with the rich Malli ecosystem, including Reitit
   middlewares, coercion, and advanced validation features.
  
   Why Schemallic?
   - Love schema.core's clean, readable syntax
   - Need Malli's ecosystem (Reitit, coercion, middlewares)
   - Want seamless interoperability between both worlds
   - Desire better performance and error messages from Malli
  
   The Bridge Concept:
   Write your schemas in schema.core syntax -> Schemallic converts to Malli -> 
   Use with Reitit middleware, Malli coercion, and the full Malli ecosystem
   
   ## Quick Start

   (require '[schemallic.core :as s]
            '[schemallic.malli :as m]
            '[schemallic.ops :as o]
            '[schemallic.gen :as g])

   ;; 1. Define reusable schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def CreateUserRequest {:name s/Str :email s/Str})

   ;; 2. Create validated variables  
   (s/def current-user :- User {:id 1 :name \"Alice\" :email \"alice@example.com\"})
   (s/def max-retries :- s/Int 3)

   ;; 3. Define validated functions
   (s/defn create-user :- User
     [req :- CreateUserRequest]
     {:id (rand-int 1000) 
      :name (:name req) 
      :email (:email req)})

   Once schemas are defined here, the rest of the ecosystem operates on them:

   schemallic.malli  - Validate data and introspect schemas
   (m/validate User {:id 1 :name \"Alice\"})   ; => true
   (m/explain User {:id \"bad\"})              ; => error details
   (m/form User)                               ; => [:map [:id :int] ...]

   schemallic.ops    - Compare and combine schemas
   (o/equal User CreateUserRequest)           ; => false
   (o/extend User {:age s/Int})               ; => [:map ...]
   (o/merge User {:id s/Str})                 ; => [:map ...]

   schemallic.gen    - Generate random schemas and test data
   (g/gen-data User)                          ; => {:id 42, :name \"abc\", ...}
   (g/gen-data User {:id 99})                 ; => {:id 99, :name \"xyz\", ...}
   (g/gen-schema 3 2)                         ; => random schema map

   ## Reitit Integration

   (require '[reitit.ring :as ring]
            '[reitit.coercion.malli :as malli-coercion])

   ;; Define schemas with schema.core syntax
   (s/def CreateUserRequest {:name s/Str :email s/Str})
   (s/def UserResponse {:id s/Int :name s/Str :email s/Str})

   ;; Use directly in Reitit routes - no conversion needed!
   (def routes
     [[\"/api\"
       [\"/users\" {:post {:parameters {:body CreateUserRequest}
                          :responses {200 {:body UserResponse}}
                          :handler create-user-handler}}]]])

   ## Why Malli Integration?

   - High-performance validation
   - Rich error messages with path information  
   - Seamless Reitit middleware compatibility
   - Advanced coercion capabilities
   - JSON Schema generation
   - OpenAPI integration"
  (:refer-clojure :exclude [defn Inst])
  (:require
   [schema.core :as s]
   [schemallic.converter.core]
   [schemallic.internals.def-macro.detect :refer [regular-def-with-docstring?
                                                  schema-def-form?
                                                  schema-def-with-docstring?
                                                  validated-var-form?
                                                  validated-var-with-docstring?]]
   [schemallic.internals.def-macro.expand :refer [regular-def-expansion
                                                  schema-def-expansion
                                                  validated-var-expansion]]
   [schemallic.internals.defn-macro.check :refer [check-return-type]]
   [schemallic.internals.defn-macro.form :refer [arg-validation-form
                                                 destructure-let-form
                                                 normalize-arities-form
                                                 return-validation-form]]
   [schemallic.internals.defn-macro.parse :refer [parse-args-type
                                                  parse-return-type]]
   [schemallic.internals.fn-schema.build :refer [build-fn-schema
                                                 build-multi-arity-schema]]))

;; Schema.core wrappers
(def Int
  "Any integral number (Long, Integer, BigInteger, etc.).

   ## Examples:

   (s/def UserId s/Int)
   (m/validate UserId 42)    ; => true
   (m/validate UserId 3.14)  ; => false
   (m/validate UserId \"42\") ; => false"
  s/Int)

(def Str
  "A string value.

   ## Examples:

   (s/def Username s/Str)
   (m/validate Username \"alice\") ; => true
   (m/validate Username 42)       ; => false
   (m/validate Username nil)      ; => false"
  s/Str)

(def Keyword
  "A Clojure keyword.

   ## Examples:

   (s/def Status s/Keyword)
   (m/validate Status :active)   ; => true
   (m/validate Status \"active\") ; => false
   (m/validate Status :a/b)      ; => true (namespaced keywords too)"
  s/Keyword)

(def Symbol
  "A Clojure symbol.

   ## Examples:

   (s/def FnName s/Symbol)
   (m/validate FnName 'my-fn)  ; => true
   (m/validate FnName :my-fn)  ; => false"
  s/Symbol)

(def Num
  "Any number (Long, Double, BigDecimal, etc.).

   ## Examples:

   (s/def Price s/Num)
   (m/validate Price 9.99)  ; => true
   (m/validate Price 42)    ; => true
   (m/validate Price \"9\")  ; => false"
  s/Num)

(def Bool
  "Boolean true or false. Does not coerce truthy/falsy values.

   ## Examples:

   (s/def IsActive s/Bool)
   (m/validate IsActive true)  ; => true
   (m/validate IsActive false) ; => true
   (m/validate IsActive 1)     ; => false
   (m/validate IsActive nil)   ; => false"
  s/Bool)

(def Inst
  "A java.util.Date / #inst timestamp.

   ## Examples:

   (s/def CreatedAt s/Inst)
   (m/validate CreatedAt #inst \"2024-01-01\") ; => true
   (m/validate CreatedAt \"2024-01-01\")       ; => false"
  s/Inst)

(def Uuid
  "A java.util.UUID / #uuid value.

   ## Examples:

   (s/def TraceId s/Uuid)
   (m/validate TraceId #uuid \"550e8400-e29b-41d4-a716-446655440000\") ; => true
   (m/validate TraceId \"550e8400-e29b-41d4-a716-446655440000\")       ; => false"
  s/Uuid)

(def Any
  "Any value, including nil. Use as a wildcard or escape hatch.

   ## Examples:

   (s/def Metadata {s/Keyword s/Any})
   (m/validate Metadata {:foo 1 :bar \"x\" :baz nil}) ; => true"
  s/Any)

(def pred
  "Schema defined by an arbitrary predicate function.

   ## Examples:

   (s/def PositiveInt (s/pred pos? 'pos?))
   (m/validate PositiveInt 5)  ; => true
   (m/validate PositiveInt -1) ; => false
   (m/validate PositiveInt 0)  ; => false"
  s/pred)

(def eq
  "A schema that only accepts a single specific value.

   ## Examples:

   (s/def AdminRole (s/eq :admin))
   (m/validate AdminRole :admin)  ; => true
   (m/validate AdminRole :user)   ; => false

   (s/def Zero (s/eq 0))
   (m/validate Zero 0)  ; => true
   (m/validate Zero 1)  ; => false"
  s/eq)

(def maybe
  "A value that must either be nil or satisfy the given schema.

   ## Examples:

   (s/def OptionalName (s/maybe s/Str))
   (m/validate OptionalName \"Alice\") ; => true
   (m/validate OptionalName nil)      ; => true
   (m/validate OptionalName 42)       ; => false"
  s/maybe)

(def enum
  "A value that must be equal to one of the given options.

   ## Examples:

   (s/def Role (s/enum :admin :user :guest))
   (m/validate Role :admin)  ; => true
   (m/validate Role :guest)  ; => true
   (m/validate Role :owner)  ; => false

   (s/def Direction (s/enum \"north\" \"south\" \"east\" \"west\"))"
  s/enum)

(def cond-pre
  "Conditional schema that selects a branch based on each schema's precondition.

   Tests each schema's precondition in order - the first match is used and
   validated against. Unlike either, there is no backtracking on failure.

   Only suitable for mutually exclusive types (e.g. Int vs Str).
   For overlapping shapes (e.g. two maps), use conditional with explicit predicates.

   ## Examples:

   (s/def NumOrStr (s/cond-pre s/Int s/Str))
   (m/validate NumOrStr 42)    ; => true
   (m/validate NumOrStr \"hi\") ; => true"
  s/cond-pre)

(def constrained
  "A schema with an additional post-condition predicate.

   Validates the value against the base schema first, then runs the predicate.
   Produces better error messages than wrapping with pred alone, and
   works well with coercion since the predicate runs after coercion.

   ## Examples:

   (s/def PositiveInt (s/constrained s/Int pos?))
   (m/validate PositiveInt 5)  ; => true
   (m/validate PositiveInt -1) ; => false"
  s/constrained)

(def conditional
  "Conditional schema with explicit predicates, like cond for schemas.

   Takes pairs of (pred schema), validates against the first schema whose
   pred returns true. Throws if no condition matches. Use :else as a fallback.
   More efficient than either - only one schema is checked.

   ## Examples:

   (s/def IdOrName (s/conditional integer? s/Int string? s/Str))
   (m/validate IdOrName 1)      ; => true
   (m/validate IdOrName \"bob\") ; => true

   (s/def Shape (s/conditional #(= :circle (:type %)) Circle
                               #(= :rect   (:type %)) Rect
                               :else                  s/Any))"
  s/conditional)

(def either
  "A value that must satisfy at least one schema in schemas.

   Deprecated in schema.core, but fully supported by schemallic.
   Prefer `conditional` or `cond-pre` for new code.

   ## Examples:

   (s/def NumOrStr (s/either s/Int s/Str))
   (m/validate NumOrStr 42)    ; => true
   (m/validate NumOrStr \"hi\") ; => true"
  s/either)

(def both
  "A value that must satisfy every schema in schemas.

   Deprecated in schema.core, but fully supported by schemallic.
   Prefer `constrained` for new code.

   ## Examples:

   (s/def PosInt (s/both s/Int (s/pred pos?)))
   (m/validate PosInt 5)   ; => true
   (m/validate PosInt -1)  ; => false"
  s/both)

(def recursive
  "Support for (mutually) recursive schemas by passing a var that points to a
   schema, e.g. (s/recursive #'ExampleRecursiveSchema).

   Converts to a self-contained Malli [:schema {:registry ...} key] form whose
   self-references resolve locally via [:ref key].

   ## Examples:

   (declare Tree)
   (s/def Tree {:value s/Int :children [(s/recursive #'Tree)]})
   (m/validate Tree {:value 1 :children [{:value 2 :children []}]}) ; => true"
  s/recursive)

(def optional-key
  "Marks a map key as optional. Absent keys are valid, present ones are validated.

   ## Examples:

   (s/def User {:id s/Int :name s/Str (s/optional-key :age) s/Int})
   (m/validate User {:id 1 :name \"Alice\"})         ; => true
   (m/validate User {:id 1 :name \"Alice\" :age 30}) ; => true"
  s/optional-key)

(defmacro =>
  "Defines a function schema. Produces a Malli [:-> ...] schema directly.

   ## Single arity:

   (s/=> s/Int s/Int s/Int)       ; => [:-> :int :int :int]
   (s/=> s/Str s/Str)              ; => [:-> :string :string]

   ## Multi-arity:

   (s/=> (=> s/Str s/Str)
         (=> s/Str s/Str s/Int))
   ; => [:function [:-> :string :string] [:-> :string :int :string]]

   ## Used with s/def:

   (s/def AddFn (s/=> s/Int s/Int s/Int))
   (s/def ParseFn (s/=> (=> s/Str s/Str)
                        (=> s/Str s/Str s/Int)))

   Args: In single-arity mode, first arg is return type, rest are arg types.
         In multi-arity mode, each arg is an (=> ReturnType ArgType ...) form."
  [& args]
  (if (and (list? (first args))
           (= '=> (ffirst args)))
    ;; Multi-arity: (=> ...) (=> ...) ...
    (build-multi-arity-schema args)
    ;; Single arity: Ret Arg1 Arg2 ...
    (let [ret (first args)
          fargs (rest args)]
      (build-fn-schema ret fargs))))

;; Schemallic macros
(defmacro def
  "Define a named schema OR a validated variable with Schema.core type annotations.

   ## Examples:

   ;; Schema definitions (reusable types)
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def Post {:author User :content s/Str :created s/Inst})

    ;; Validated variables (runtime validation)
    (s/def username :- s/Str \"john\")
    (s/def config :- {:port s/Int} {:port 3000})

    ;; Validated variable with metadata on the symbol
    (s/def ^{:doc {:summary \"A username\"}} username :- s/Str \"john\")

    ;; Validated variable with docstring
    (s/def username \"The user's name\" :- s/Str \"john\")

    ;; Validated variable with both docstring and metadata
    (s/def ^{:doc {:summary \"A username\"}} username \"The user's name\" :- s/Str \"john\")

    ;; Closed vs open schemas (via ^{} reader metadata on the map)
    (s/def StrictUser ^{:closed true} {:id s/Int :name s/Str})  ; no extra keys allowed
    (s/def FlexibleUser ^{:closed false} {:id s/Int :name s/Str})  ; extra keys allowed

    ;; Docstring + reader metadata (both on the schema)
    (s/def UserProfile
      \"A validated user profile\"
      ^{:author \"team\" :version \"1.0\"}
      {:id s/Int :name s/Str :email s/Str})

    ;; Docstring + with-meta (both on the schema)
    (s/def UserProfile
      \"A validated user profile\"
      (with-meta {:id s/Int :name s/Str :email s/Str}
                 {:author \"team\" :version \"1.0\"}))

    ;; with-meta alone (no docstring)
    (s/def UserProfile
      (with-meta {:id s/Int :name s/Str :email s/Str}
                 {:author \"team\" :version \"1.0\"}))

    ;; Entry-level metadata (via ^{} on individual schema values)
    (s/def User {:id s/Int
                 :name s/Str
                 :email ^{:required true :doc \"Primary email\"} s/Str})

    ## Validation Behavior

    For schema definitions (name schema):
    - Registers schema for use in nested/recursive references
    - Applies closed/open map semantics based on ^{} metadata on the schema map
    - Entry-level ^{} metadata becomes Malli entry properties

    For validated variables (name :- schema value):
    - Initial value is validated against schema at definition time
    - Failures throw ExceptionInfo with detailed Malli explanations
    - Metadata (reader ^{} or with-meta) on the symbol is preserved on the var
    - Docstrings are preserved on the var as :doc metadata

    ## Metadata Placement

    Schema definitions and validated variables handle metadata differently:

    Schema definitions (name schema):
    - Metadata goes on the schema VALUE (the map/vector/set)
    - Becomes Malli properties via apply-meta (e.g. ^{:closed true} -> [:map {:closed true} ...])
    - ^{:doc \"...\"}, ^{:author \"...\"}, ^{:version \"...\"} are stripped from Malli
      (they belong on the var, not in the schema definition)

    Validated variables (name :- schema value):
    - Metadata goes on the SYMBOL (which becomes the var)
    - Survives as Clojure var metadata (visible via (meta #'name), doc, etc.)
    - Does NOT become Malli properties (the schema is separate from the var)

    In short: schema metadata -> Malli properties, var metadata -> Clojure tooling.
    If you need both, use a schema definition with metadata on the schema value,
    then reference it in a validated variable.
   
    Syntax:
    ; Define reusable schema
    (def name schema)
    (def name ^{:closed true} schema)
    (def name \"docstring\" schema)
    (def name \"docstring\" ^{:closed true} schema)
    (def name \"docstring\" (with-meta schema meta))
    (def name (with-meta schema meta))
    (def name ^{:doc \"...\"} schema)

   ; Define validated variable (metadata on the symbol, not the schema)
   (def name :- schema value)
   (def name \"docstring\" :- schema value)
   (def ^{:doc {:any :map}} name :- schema value)
   (def ^{:doc {:any :map}} name \"docstring\" :- schema value)
   (def (with-meta name {:doc \"desc\"}) :- schema value)
   (def (with-meta name {:doc {:summary \"s\"}}) \"docstring\" :- schema value)"
  [& args]
  (cond
    ;; Case: (def name "docstring" :- schema value)
    (validated-var-with-docstring? args)
    (let [[sym docstring _arrow schema value] args]
      (validated-var-expansion sym schema docstring value))

    ;; Case: (def name :- schema value)
    (validated-var-form? args)
    (let [[sym _arrow schema value] args]
      (validated-var-expansion sym schema value))

    ;; Case: (def name "docstring" schema)
    (schema-def-with-docstring? args)
    (let [[sym docstring schema] args]
      (schema-def-expansion sym docstring schema))

    ;; Case: (def name "docstring" value)
    (regular-def-with-docstring? args)
    (let [[sym docstring value] args]
      (regular-def-expansion sym docstring value))

    ;; Case: (def name schema)
    (schema-def-form? args)
    (let [[sym schema] args]
      (schema-def-expansion sym schema))

    :else
    (let [arg-count (count args)
          msg (str "Invalid def syntax: got " arg-count " arguments.\n"
                   "Supported forms:\n"
                   "  (def name schema)                    ; Schema definition\n"
                   "  (def name \"docstring\" value)         ; Regular variable with docstring\n"
                   "  (def name :- schema value)           ; Validated variable\n"
                   "  (def name \"docstring\" :- schema value)  ; Validated variable with docstring\n"
                   "Schema definitions with docstrings should use with-meta:\n"
                   "  (def UserSchema (with-meta {:id s/Int} {:doc \"A user schema\"}))\n"
                   "Provided: " (pr-str args))]
      (throw (ex-info msg
                      {:args args
                       :arg-count arg-count
                       :expected "One of the supported def forms"})))))

(defmacro defn
  "Define a function with Schema.core type annotations using Malli validation.
  
   Like schema.core/defn, but always validates - no need for with-fn-validation.
   Uses Malli under the hood for faster validation and richer error messages.

   ## Examples:

   ;; Basic function with validation
   (s/defn add-numbers :- s/Num
     [x :- s/Num y :- s/Num]
     (+ x y))

   ;; Function with complex schemas
   (s/defn create-user :- User
     [name :- s/Str age :- s/Int]
     {:id (rand-int 1000) :name name :age age})

   ;; Multi-arity functions (all arities share same return schema)
   (s/defn greet :- s/Str
     ([name :- s/Str]
      (str \"Hello \" name))
     ([first :- s/Str last :- s/Str]
      (str \"Hello \" first \" \" last)))

   ;; Map destructuring
   (s/defn greet-user :- s/Str
     [{:keys [name age]} :- {:name s/Str :age s/Int}]
     (str \"Hello \" name \", age \" age))

   ;; Vector destructuring
   (s/defn sum-coords :- s/Int
     [[x y z] :- [s/Int s/Int s/Int]]
     (+ x y z))

   ;; Mixed: destructured + simple args
   (s/defn format-user :- s/Str
     [{:keys [id name]} :- {:id s/Int :name s/Str}
      prefix :- s/Str]
     (str prefix \" #\" id \" \" name))

   ;; Nested map destructuring
   (s/defn person-address :- s/Str
     [{:keys [name] {:keys [street city]} :address} :- {:name s/Str :address {:street s/Str :city s/Str}}]
     (str name \" lives at \" street \", \" city))

   ;; Nested vector destructuring
   (s/defn sum-nested :- s/Int
     [[x [y z]] :- [s/Int [s/Int s/Int]]]
     (+ x y z))

   ;; Rest args with map destructuring
   (s/defn greet-with-opts :- s/Str
     [name :- s/Str & {:keys [greeting]} :- {:greeting s/Str}]
     (str (or greeting \"Hello\") \", \" name))

   ;; Rest args with vector destructuring
   (s/defn sum-rest :- s/Int
     [x :- s/Int & [y z] :- [s/Int s/Int]]
     (+ x (or y 0) (or z 0)))

     ;; Rest args with mixed destructuring
     (s/defn log-event :- s/Str
       [event :- s/Keyword & {:keys [level msg] :as opts} :- {:level s/Str :msg s/Str}]
       (str (name event) \" [\" level \"] \" msg))

     ;; :or defaults (keys with defaults are marked {:optional true})
     (s/defn greet :- s/Str
       [{:keys [name greeting] :or {greeting \"Hello\"}} :- {:name s/Str :greeting s/Str}]
       (str greeting \", \" name))

    ;; :syms destructuring
    (s/defn get-user :- s/Str
      [{user-name 'name user-age 'age} :- {'name s/Str 'age s/Int}]
      (str user-name \" is \" user-age))

    ## Validation Behavior

   - Arguments validated on function entry
   - Return value validated before exit
   - Destructuring: map/vector/mixed args validated against their schema; nested forms validated recursively
   - Rest args (`&`): sequences converted to maps/vectors before validation, nil rest args skipped
   - Failures throw ExceptionInfo:
     - 'Argument validation failed: <details>'
     - 'Return value validation failed: <details>'

    ## Malli Metadata

    Attaches :malli/schema to the var (same as malli.dev/start! expects):

    (:malli/schema (meta #'add-numbers))
    ; => [:-> :num :num :num]

    ## Limitations

   - Return schema must be on function name (not the arg vector)
   - Schema metadata only processed on top-level arguments
   - No final attr-map support on multi-arity functions
   
   Syntax:
   ; Define reusable function
   (s/defn fn-name :- ReturnSchema
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))
   (s/defn fn-name :- ReturnSchema
     \"docstring\" 
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))
   (s/defn ^{:doc {:any :map}} fn-name :- ReturnSchema
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))
   (s/defn ^{:doc {:any :map}} fn-name :- ReturnSchema
     \"docstring\"
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))"
  [fn-name & args]
  (let [[return-type forms] (parse-return-type args)
        [docstring remaining-forms] (if (and (seq forms)
                                             (string? (first forms)))
                                      [(first forms) (rest forms)]
                                      [nil forms])
        arities (normalize-arities-form remaining-forms)
        ;; Build arg-specs for each arity (for schema generation)
        arity-specs (for [[arg-vec & _body] arities]
                      (parse-args-type arg-vec))
        ;; Generate Malli schema form for var metadata
        malli-schema-form (when return-type
                            (if (= 1 (count arity-specs))
                              ;; Single arity: [:-> arg1 arg2 ... ret]
                              (build-fn-schema return-type
                                               (map :schema (first arity-specs)))
                              ;; Multi-arity: [:function [:-> ...] ...]
                              (build-multi-arity-schema
                               (map (fn [specs] (apply list '=> return-type (map :schema specs)))
                                    arity-specs))))
        ;; Build Schema.core function schema for :schema metadata
        ;; (=> RetType ArgType1 ArgType2 ...) — same format as schema.core/defn
        schema-core-forms
        (when return-type
          (if (= 1 (count (seq arity-specs)))
            ;; Single arity: (=> RetType ArgType1 ArgType2 ...)
            (list (apply list 'schema.core/=> return-type
                         (mapv :schema (first arity-specs))))
            ;; Multi-arity: one (=> ...) per arity
            (mapv (fn [specs]
                    (apply list 'schema.core/=> return-type
                           (mapv :schema specs)))
                  arity-specs)))
        ;; Build :raw-arglists — annotated arglists like ([x :- s/Int y :- s/Str])
        raw-arglists (mapv (fn [[arg-vec & _]] arg-vec) arities)
        ;; Build the function with optional docstring and schema metadata
        fn-form
        `(clojure.core/defn ~fn-name
           ~@(when docstring [docstring])
           ~@(for [[arg-vec & body] arities]
               (let [arg-specs (parse-args-type arg-vec)
                      ;; Separate regular args from rest arg
                     regular-specs (remove :rest arg-specs)
                     rest-spec     (first (filter :rest arg-specs))
                      ;; Build arg-names: [x y & rest__123]
                     arg-names (vec (concat
                                     (map #(or (:temp-sym %) (:sym %)) regular-specs)
                                     (when rest-spec
                                       ['& (or (:temp-sym rest-spec) (:sym rest-spec))])))
                     _ (check-return-type fn-name body return-type arg-specs)
                     raw-body (if return-type
                                [(return-validation-form fn-name return-type body)]
                                body)
                      ;; Validation forms + destructure let wrapping body
                     validated-body (concat
                                     (map arg-validation-form arg-specs)
                                     (destructure-let-form arg-specs raw-body))]
                 `(~arg-names ~@validated-body))))]

    (if malli-schema-form
      ;; With schema: emit defn + metadata on both fn object and var
      (let [schema-val (if (= 1 (count schema-core-forms))
                         (first schema-core-forms)
                         schema-core-forms)]
        `(do ~fn-form
             ;; Attach :schema to the function object itself (for schema.core/fn-schema)
             (alter-var-root #'~fn-name vary-meta assoc :schema ~schema-val)
             ;; Attach :malli/schema and :raw-arglists to the var (for schemallic/malli.dev)
             (alter-meta! #'~fn-name assoc
                          :malli/schema ~malli-schema-form
                          :schema ~schema-val
                          :raw-arglists '~raw-arglists)
             #'~fn-name))
      ;; Without schema: emit plain defn
      fn-form)))
