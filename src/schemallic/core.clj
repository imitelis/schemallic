;; Copyright (c) David Saavedra (imitelis). All rights reserved.
;; The use and distribution terms for this software are covered by the
;; Eclipse Public License 1.0 (https://opensource.org/license/epl-1-0/)
;; which can be found in the file LICENSE at the root of this distribution.
;; By using this software in any fashion, you are agreeing to be bound by
;; the terms of this license.
;; You must not remove this notice, or any other, from this software.

(ns schemallic.core
  "`schemallic` = `schema` + `malli` + `pydantic`

   Schemallic unifies `schema.core` contracts, `malli` machinery, and `pydantic`-like validations — plus *much more*.

   Schemallic is a cross-ecosystem *schema* toolkit for Clojure: it keeps the `schema.core`
   syntax you already know, adds `pydantic`-style inline constraints, and runs validation,
   coercion and schema ops through `malli`. It generates random schemas and seeded data,
   compares and combines schemas, and offers *optional* `reitit` integration.

   A *semantic bridge* between `schema.core` and `malli`.

   ## Quick Start

   ```clojure
   (require '[schemallic.core :as s]
            '[schemallic.malli :as m]
            '[schemallic.ops :as o]
            '[schemallic.gen :as g])

   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def CreateUserRequest {:name s/Str :email s/Str})

   (s/def current-user :- User {:id 1 :name \"Alice\" :email \"alice@example.com\"})
   (s/def max-retries :- s/Int 3)

   (s/defn create-user :- User
     [req :- CreateUserRequest]
     {:id (rand-int 1000)
      :name (:name req)
      :email (:email req)})
   ```

   Once schemas are defined here, the rest of the ecosystem operates on them.

   `schemallic.malli` validates data and introspects schemas:

   ```clojure
   (m/validate User {:id 1 :name \"Alice\" :email \"alice@example.com\"})
   (m/explain User {:id \"bad\"})
   (m/form User)
   ```

   These return `true`, an error map, and `[:map {:closed true} [:id :int] ...]`.

   `schemallic.ops` compares and combines schemas:

   ```clojure
   (o/equal User CreateUserRequest)
   (o/extend User {:age s/Int})
   (o/merge User {:id s/Str})
   ```

   These return `false`, then Malli map schemas.

   `schemallic.gen` generates random schemas and test data:

   ```clojure
   (g/gen-data User 42)
   (g/gen-data User {:id 99} 42)
   (g/gen-schema 3 2)
   ```

   `schemallic.core` provides schema wrappers, combinators, and macros (`def`, `defn`, `=>`).

   ## Wrappers

   Schema:
   - `Int` (integer)
   - `Str` (string)
   - `Num` (number: int, float, ratio)
   - `Bool` (true or false)
   - `Any` (any value)
   - `Keyword` (keyword)
   - `Symbol` (symbol)
   - `Inst` (`java.util.Date` / `#inst`)
   - `Uuid` (`java.util.UUID` / `#uuid`)
   - `pred` (arbitrary predicate)
   - `eq` (exact value equality)
   - `maybe` (nil or schema)
   - `enum` (one of values)
   - `cond-pre` (conditional on type)
   - `constrained` (schema with post-condition)
   - `conditional` (explicit predicate/schema pairs)
   - `either` (union, deprecated)
   - `both` (intersection, deprecated)
   - `recursive` (self-referential schema)
   - `optional-key` (optional map key)
   - `=>` (function schema)

   ## Macros

   Schemallic:
   - `def` (schema, validated var, or regular var)
   - `defn` (validated function with args and return)

   ## Props

   Numeric:
   - `:gt :lt :ge :le :min :max :multiple-of :positive :negative :even :odd`
   - `:max-digits :min-digits :decimal-places :divisor-of :finite`
   String:
   - `:min-length :max-length :pattern :re :starts-with :ends-with :contains`
   - `:not-contains :lower-case :upper-case :non-blank :blank :format`
   Collection:
   - `:min-count :max-count :non-empty :empty :distinct`
   - `:unique-items :unique :sorted :sorted-desc :contains`
   Generic:
   - `:pred :fn`

   Usage:

   ```clojure
   ^{:min 0 :max 100} s/Int
   {:age ^{:min 18} s/Int}
   ```"
  (:refer-clojure :exclude [defn Inst])
  (:require
   [schema.core :as s]
   [schemallic.converter.core]
   [schemallic.internals.def-macro.expand :refer [regular-def-expansion
                                                  schema-def-expansion
                                                  validated-var-expansion]]
   [schemallic.internals.def-macro.parse :refer [parse-def-args]]
   [schemallic.internals.def-macro.registry]
   [schemallic.internals.defn-macro.check :refer [check-return-type]]
   [schemallic.internals.defn-macro.form :refer [arg-validation-form
                                                 destructure-let-form
                                                 return-validation-form]]
   [schemallic.internals.defn-macro.parse :refer [parse-defn-args]]
   [schemallic.internals.fn-schema.build :refer [build-fn-schema
                                                 build-multi-arity-schema]]
   [schemallic.internals.fn-schema.parse :refer [parse-fn-schema-args]]))

;; Schema

(def Int
  "Any integral number (Long, Integer, BigInteger, etc.).

   ## Examples

   ```clojure
   (s/def UserId s/Int)
   (m/validate UserId 42)
   (m/validate UserId 3.14)
   (m/validate UserId \"42\")
   ```

   **Result:** `true`, `false`, `false`."
  s/Int)

(def Str
  "A string value.

   ## Examples

   ```clojure
   (s/def Username s/Str)
   (m/validate Username \"alice\")
   (m/validate Username 42)
   (m/validate Username nil)
   ```

   **Result:** `true`, `false`, `false`."
  s/Str)

(def Keyword
  "A Clojure keyword.

   ## Examples

   ```clojure
   (s/def Status s/Keyword)
   (m/validate Status :active)
   (m/validate Status \"active\")
   (m/validate Status :a/b)
   ```

   **Result:** `true`, `false`, `true`. Namespaced keywords are valid."
  s/Keyword)

(def Symbol
  "A Clojure symbol.

   ## Examples

   ```clojure
   (s/def FnName s/Symbol)
   (m/validate FnName 'my-fn)
   (m/validate FnName :my-fn)
   ```

   **Result:** `true`, `false`."
  s/Symbol)

(def Num
  "Any number (Long, Double, BigDecimal, etc.).

   ## Examples

   ```clojure
   (s/def Price s/Num)
   (m/validate Price 9.99)
   (m/validate Price 42)
   (m/validate Price \"9\")
   ```

   **Result:** `true`, `true`, `false`."
  s/Num)

(def Bool
  "Boolean true or false. Does not coerce truthy/falsy values.

   ## Examples

   ```clojure
   (s/def IsActive s/Bool)
   (m/validate IsActive true)
   (m/validate IsActive false)
   (m/validate IsActive 1)
   (m/validate IsActive nil)
   ```

   **Result:** `true`, `true`, `false`, `false`."
  s/Bool)

(def Inst
  "A java.util.Date / #inst timestamp.

   ## Examples

   ```clojure
   (s/def CreatedAt s/Inst)
   (m/validate CreatedAt #inst \"2024-01-01\")
   (m/validate CreatedAt \"2024-01-01\")
   ```

   **Result:** `true`, `false`."
  s/Inst)

(def Uuid
  "A java.util.UUID / #uuid value.

   ## Examples

   ```clojure
   (s/def TraceId s/Uuid)
   (m/validate TraceId #uuid \"550e8400-e29b-41d4-a716-446655440000\")
   (m/validate TraceId \"550e8400-e29b-41d4-a716-446655440000\")
   ```

   **Result:** `true`, `false`."
  s/Uuid)

(def Any
  "Any value, including nil. Use as a wildcard or escape hatch.

   ## Examples

   ```clojure
   (s/def Metadata {s/Keyword s/Any})
   (m/validate Metadata {:foo 1 :bar \"x\" :baz nil})
   ```

   **Result:** `true`."
  s/Any)

(def pred
  "Schema defined by an arbitrary predicate function.

   ## Examples

   ```clojure
   (s/def PositiveInt (s/pred pos? 'pos?))
   (m/validate PositiveInt 5)
   (m/validate PositiveInt -1)
   (m/validate PositiveInt 0)
   ```

   **Result:** `true`, `false`, `false`."
  s/pred)

(def eq
  "A schema that only accepts a single specific value.

   ## Examples

   ```clojure
   (s/def AdminRole (s/eq :admin))
   (m/validate AdminRole :admin)
   (m/validate AdminRole :user)

   (s/def Zero (s/eq 0))
   (m/validate Zero 0)
   (m/validate Zero 1)
   ```

   **Result:** `true`, `false`, then `true`, `false`."
  s/eq)

(def maybe
  "A value that must either be nil or satisfy the given schema.

   ## Examples

   ```clojure
   (s/def OptionalName (s/maybe s/Str))
   (m/validate OptionalName \"Alice\")
   (m/validate OptionalName nil)
   (m/validate OptionalName 42)
   ```

   **Result:** `true`, `true`, `false`."
  s/maybe)

(def enum
  "A value that must be equal to one of the given options.

   ## Examples

   ```clojure
   (s/def Role (s/enum :admin :user :guest))
   (m/validate Role :admin)
   (m/validate Role :guest)
   (m/validate Role :owner)

   (s/def Direction (s/enum \"north\" \"south\" \"east\" \"west\"))
   ```

   **Result:** `true`, `true`, `false`."
  s/enum)

(def cond-pre
  "Conditional schema with explicit predicate/schema pairs.

   Converts each pair to `[:and [:fn pred] schema]` under `[:or ...]`; a value
   passes when any branch matches. No greedy first-match behavior.

   ## Examples

   ```clojure
   (s/def NumOrStr (s/cond-pre integer? s/Int string? s/Str))
   (m/validate NumOrStr 42)
   (m/validate NumOrStr \"hi\")
   ```

   **Result:** `true`, `true`."
  s/cond-pre)

(def constrained
  "A schema with an additional post-condition predicate.

   Validates the value against the base schema first, then runs the predicate.
   Produces better error messages than wrapping with `pred` alone and works well
   with coercion since the predicate runs after coercion.

   ## Examples

   ```clojure
   (s/def PositiveInt (s/constrained s/Int pos?))
   (m/validate PositiveInt 5)
   (m/validate PositiveInt -1)
   ```

   **Result:** `true`, `false`."
  s/constrained)

(def conditional
  "Conditional schema with explicit predicates, like `cond` for schemas.

   Takes pairs of `(pred schema)` and converts to `[:or ...]` of
   `[:and [:fn pred] schema]` branches. No match returns false unless `:else` exists.

   ## Examples

   ```clojure
   (s/def IdOrName (s/conditional integer? s/Int string? s/Str))
   (m/validate IdOrName 1)
   (m/validate IdOrName \"bob\")

   (s/def Shape (s/conditional #(= :circle (:type %)) Circle
                               #(= :rect   (:type %)) Rect
                               :else                  s/Any))
   ```

   **Result:** `true`, `true`."
  s/conditional)

(def either
  "A value that must satisfy at least one schema in schemas.

   Deprecated in `schema.core`, but fully supported by Schemallic.
   Prefer `conditional` or `cond-pre` for new code.

   ## Examples

   ```clojure
   (s/def NumOrStr (s/either s/Int s/Str))
   (m/validate NumOrStr 42)
   (m/validate NumOrStr \"hi\")
   ```

   **Result:** `true`, `true`."
  s/either)

(def both
  "A value that must satisfy every schema in schemas.

   Deprecated in `schema.core`, but fully supported by Schemallic.
   Prefer `constrained` for new code.

   ## Examples

   ```clojure
   (s/def PosInt (s/both s/Int (s/pred pos?)))
   (m/validate PosInt 5)
   (m/validate PosInt -1)
   ```

   **Result:** `true`, `false`."
  s/both)

(def recursive
  "Support for mutually recursive schemas by passing a var that points to a
   schema, e.g. `(s/recursive #'ExampleRecursiveSchema)`.

   Converts to a self-contained Malli `[:schema {:registry ...} key]` form whose
   self-references resolve locally via `[:ref key]`.

   ## Examples

   ```clojure
   (declare Tree)
   (s/def Tree {:value s/Int :children [(s/recursive #'Tree)]})
   (m/validate Tree {:value 1 :children [{:value 2 :children []}]})
   ```

   **Result:** `true`."
  s/recursive)

(def optional-key
  "Marks a map key as optional. Absent keys are valid, present ones are validated.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str (s/optional-key :age) s/Int})
   (m/validate User {:id 1 :name \"Alice\"})
   (m/validate User {:id 1 :name \"Alice\" :age 30})
   ```

   **Result:** `true`, `true`."
  s/optional-key)

(defmacro =>
  "Defines a function schema. Produces a Malli `[:-> ...]` schema directly.

   ## Single arity

   ```clojure
   (s/=> s/Int s/Int s/Int)
   (s/=> s/Str s/Str)
   ```

   These produce `[:-> :int :int :int]` and `[:-> :string :string]`.

   ## Multi arity

   ```clojure
   (s/=> (=> s/Str s/Str)
         (=> s/Str s/Str s/Int))
   ```

   Produces `[:function [:-> :string :string] [:-> :string :int :string]]`.

   ## With `s/def`

   ```clojure
   (s/def AddFn (s/=> s/Int s/Int s/Int))
   (s/def ParseFn (s/=> (=> s/Str s/Str)
                        (=> s/Str s/Str s/Int)))
   ```

   **Args:** in single-arity mode, first arg is the return type and the rest are arg types.
   In multi-arity mode, each arg is an `(=> ReturnType ArgType ...)` form."
  [& args]
  (let [{:keys [kind arities]} (parse-fn-schema-args args)]
    (case kind
      :single-arity
      (build-fn-schema (:return-type (first arities))
                       (:arg-types (first arities)))
      :multi-arity
      (build-multi-arity-schema
       (map (fn [{:keys [return-type arg-types]}]
              (apply list '=> return-type arg-types))
            arities)))))

;; Schemallic

(defmacro def
  "Define a named schema OR a validated variable with `schema.core` type annotations.

   ## Schema definitions

   ```clojure
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def Post {:author User :content s/Str :created s/Inst})
   ```

   Schema definitions are reusable types. Use `^{:closed true}` to reject extra
   keys and `^{:closed false}` or plain maps to allow them:

   ```clojure
   (s/def StrictUser ^{:closed true} {:id s/Int :name s/Str})
   (s/def FlexibleUser ^{:closed false} {:id s/Int :name s/Str})
   ```

   ## Validated variables

   ```clojure
   (s/def username :- s/Str \"john\")
   (s/def config :- {:port s/Int} {:port 3000})
   ```

   The value is validated at definition time. Metadata and docstrings can be
   attached to the symbol:

   ```clojure
   (s/def ^{:doc {:summary \"A username\"}} username :- s/Str \"john\")
   (s/def username \"The user's name\" :- s/Str \"john\")
   (s/def ^{:doc {:summary \"A username\"}} username \"The user's name\" :- s/Str \"john\")
   ```

   ## Schema metadata and docstrings

   ```clojure
   (s/def UserProfile
     \"A validated user profile\"
     ^{:author \"team\" :version \"1.0\"}
     {:id s/Int :name s/Str :email s/Str})

   (s/def UserProfile
     \"A validated user profile\"
     (with-meta {:id s/Int :name s/Str :email s/Str}
                {:author \"team\" :version \"1.0\"}))

   (s/def UserProfile
     (with-meta {:id s/Int :name s/Str :email s/Str}
                {:author \"team\" :version \"1.0\"}))

   (s/def User {:id s/Int
                :name s/Str
                :email ^{:required true :doc \"Primary email\"} s/Str})
   ```

   ## Constraint props

   ```clojure
   (s/def User {:id s/Int
                :name ^{:min-length 1 :max-length 50} s/Str
                :age ^{:min 0 :max 150} s/Int
                :email ^{:pattern \"^.*@.*$\"} s/Str
                :tags ^{:distinct true :min-count 1} [s/Str]})
   ```

   ## Validation behavior

   Schema definitions:
   - Register the schema for nested and recursive references
   - Apply closed/open map semantics from `^{}` metadata on the schema map
   - Convert entry-level `^{}` metadata to Malli entry properties

   Validated variables:
   - Validate the initial value at definition time
   - Throw ExceptionInfo with Malli explanations on failure
   - Preserve reader `^{}` or `with-meta` metadata on the var
   - Preserve docstrings as `:doc` var metadata

   Plain `(name value)` forms emit a regular `def` with no validation. Use
   `(s/def x :- s/Int 42)` for validation; `(s/def x 42)` does not validate.

   ## Metadata placement

   Schema definitions put metadata on the schema VALUE and convert it to Malli
   properties, such as `^{:closed true}` becoming `[:map {:closed true} ...]`.
   `^{:doc \"...\"}` is copied to var metadata; other keys such as `:author` and
   `:version` are dropped.

   Validated variables put metadata on the SYMBOL, so it survives as Clojure var
   metadata. It does not become a Malli property because the schema is separate.

   Use schema-value metadata for Malli properties and symbol metadata for Clojure
   tooling. To get both, define a schema with metadata and reference it in a
   validated variable.

   ## Syntax

   Reusable schemas:

   ```clojure
   (def name schema)
   (def name ^{:closed true} schema)
   (def name \"docstring\" schema)
   (def name \"docstring\" ^{:closed true} schema)
   (def name \"docstring\" (with-meta schema meta))
   (def name (with-meta schema meta))
   (def name ^{:doc \"...\"} schema)
   ```

   Validated variables:

   ```clojure
   (def name :- schema value)
   (def name :- schema \"docstring\" value)
   (def name \"docstring\" :- schema value)
   (def ^{:doc {:any :map}} name :- schema value)
   (def ^{:doc {:any :map}} name \"docstring\" :- schema value)
   (def (with-meta name {:doc \"desc\"}) :- schema value)
   (def (with-meta name {:doc {:summary \"s\"}}) \"docstring\" :- schema value)
   ```"
  [& args]
  (let [{:keys [kind doc schema value] sym :name} (parse-def-args args)]
    (case kind
      ;; Validated variable: (def name :- schema value)
      ;;                    (def name "docstring" :- schema value)
      :validated-var
      (if (some? doc)
        (validated-var-expansion sym schema doc value)
        (validated-var-expansion sym schema value))

      ;; Schema definition: (def name schema)
      ;;                    (def name "docstring" schema)
      :schema-def
      (if (some? doc)
        (schema-def-expansion sym doc schema)
        (schema-def-expansion sym schema))

      ;; Regular variable: (def name "docstring" value)
      :regular-def
      (if (some? doc)
        (regular-def-expansion sym doc value)
        (regular-def-expansion sym value)))))

(defmacro defn
  "Define a function with `schema.core` type annotations using `malli` validation.

   Like `schema.core/defn`, but always validates. Uses `malli` under the hood for
   faster validation and richer error messages.

   ## Basic usage

   ```clojure
   (s/defn add-numbers :- s/Num
     [x :- s/Num y :- s/Num]
     (+ x y))

   (s/defn create-user :- {:id s/Int :name s/Str :email s/Str}
     [name :- s/Str email :- s/Str]
     {:id (rand-int 1000) :name name :email email})
   ```

   ## Multi arity

   All arities share the same return schema:

   ```clojure
   (s/defn greet :- s/Str
     ([name :- s/Str]
      (str \"Hello \" name))
     ([first :- s/Str last :- s/Str]
      (str \"Hello \" first \" \" last)))
   ```

   ## Destructuring

   ```clojure
   (s/defn greet-user :- s/Str
     [{:keys [name age]} :- {:name s/Str :age s/Int}]
     (str \"Hello \" name \", age \" age))

   (s/defn sum-coords :- s/Int
     [[x y z] :- [s/Int s/Int s/Int]]
     (+ x y z))

   (s/defn format-user :- s/Str
     [{:keys [id name]} :- {:id s/Int :name s/Str}
      prefix :- s/Str]
     (str prefix \" #\" id \" \" name))

   (s/defn person-address :- s/Str
     [{:keys [name] {:keys [street city]} :address} :- {:name s/Str :address {:street s/Str :city s/Str}}]
     (str name \" lives at \" street \", \" city))

   (s/defn sum-nested :- s/Int
     [[x [y z]] :- [s/Int [s/Int s/Int]]]
     (+ x y z))
   ```

   Rest arguments support map, vector, and mixed destructuring:

   ```clojure
   (s/defn greet-with-opts :- s/Str
     [name :- s/Str & {:keys [greeting]} :- {:greeting s/Str}]
     (str (or greeting \"Hello\") \", \" name))

   (s/defn sum-rest :- s/Int
     [x :- s/Int & [y z] :- [s/Int s/Int]]
     (+ x (or y 0) (or z 0)))

   (s/defn log-event :- s/Str
     [event :- s/Keyword & {:keys [level msg] :as opts} :- {:level s/Str :msg s/Str}]
     (str (name event) \" [\" level \"] \" msg))
   ```

   `:or` defaults mark keys with defaults as optional, and `:syms` works too:

   ```clojure
   (s/defn greet :- s/Str
     [{:keys [name greeting] :or {greeting \"Hello\"}} :- {:name s/Str :greeting s/Str}]
     (str greeting \", \" name))

   (s/defn get-user :- s/Str
     [{user-name 'name user-age 'age} :- {'name s/Str 'age s/Int}]
     (str user-name \" is \" user-age))
   ```

   ## Constraint props

   ```clojure
   (s/def UserInput
     {:name ^{:min-length 1 :max-length 50} s/Str
      :age ^{:min 0 :max 150} s/Int
      :tags ^{:distinct true} [s/Str]})

   (s/defn create-user :- {:id s/Int :name s/Str :email s/Str :age s/Int :tags [s/Str]}
     [input :- UserInput]
     {:id (rand-int 1000)
      :name (:name input)
      :email \"user@example.com\"
      :age (:age input)
      :tags (:tags input)})
   ```

   ## Validation behavior

   - Arguments are validated on function entry
   - Return value is validated before exit
   - Map, vector, mixed, and nested destructuring are validated recursively against their schemas
   - Rest args are converted to maps or vectors before validation; nil rest args are skipped
   - Failures throw ExceptionInfo with `Argument validation failed` or `Return value validation failed`

   ## Malli metadata

   Attaches `:malli/schema` to the var, as `malli.dev/start!` expects:

   ```clojure
   (:malli/schema (meta #'add-numbers))
   ```

   Returns `[:-> :number :number :number]`.

   ## Limitations

   - Return schema must be on the function name, not the arg vector
   - `:or`-derived optionality is processed recursively through nested destructuring
   - No final attr-map support on multi-arity functions

   ## Syntax

   ```clojure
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
     (function-body))
   ```"
  [fn-name & args]
  (let [{:keys [doc return-type arities] sym :name} (parse-defn-args fn-name args)
        arity-specs (mapv :specs arities)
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
        raw-arglists (mapv :arg-vec arities)
        ;; Build the function with optional docstring and schema metadata
        fn-form
        `(clojure.core/defn ~sym
           ~@(when doc [doc])
           ~@(for [{:keys [_arg-vec specs body]} arities]
               (let [regular-specs (remove :rest specs)
                      ;; Separate regular args from rest arg
                     rest-spec     (first (filter :rest specs))
                      ;; Build arg-names: [x y & rest__123]
                     arg-names (vec (concat
                                     (map #(or (:temp-sym %) (:sym %)) regular-specs)
                                     (when rest-spec
                                       ['& (or (:temp-sym rest-spec) (:sym rest-spec))])))
                     _ (check-return-type sym body return-type specs)
                     raw-body (if return-type
                                [(return-validation-form sym return-type body)]
                                body)
                      ;; Validation forms + destructure let wrapping body
                     validated-body (concat
                                     (map arg-validation-form specs)
                                     (destructure-let-form specs raw-body))]
                 `(~arg-names ~@validated-body))))]

    (if malli-schema-form
      ;; With schema: emit defn + metadata on both fn object and var
      (let [schema-val (if (= 1 (count schema-core-forms))
                         (first schema-core-forms)
                         schema-core-forms)]
        `(do ~fn-form
             ;; Attach :schema to the function object itself (for schema.core/fn-schema)
             (alter-var-root #'~sym vary-meta assoc :schema ~schema-val)
             ;; Attach :malli/schema and :raw-arglists to the var (for schemallic/malli.dev)
             (alter-meta! #'~sym assoc
                          :malli/schema ~malli-schema-form
                          :schema ~schema-val
                          :raw-arglists '~raw-arglists)
             #'~sym))
      ;; Without schema: emit plain defn
      fn-form)))
