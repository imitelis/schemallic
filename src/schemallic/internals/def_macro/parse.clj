(ns ^:no-doc schemallic.internals.def-macro.parse
  "Def-macro argument parsing: classify and normalize raw def args.

   Uses the detect predicates to recognize each (def ...) shape and builds
   the DefArgs map the expansion fns consume."
  (:require
   [schema.core :as s]
   [schemallic.error.core :refer [raise]]
   [schemallic.internals.def-macro.detect :refer [regular-def-with-docstring?
                                                  schema-def-form?
                                                  schema-def-with-docstring?
                                                  validated-var-form?
                                                  validated-var-with-docstring?
                                                  validated-var-with-trailing-docstring?]]
   [schemallic.types.schema :refer [DefArgs]]))

(s/defn parse-def-args :- DefArgs
  "Classify and normalize the raw arg list of the schemallic def macro.

   Handles all supported shapes:
   - (def name schema)                        ; schema definition
   - (def name \"docstring\" schema)          ; schema definition with docstring
    - (def name :- schema value)               ; validated variable
    - (def name :- schema \"docstring\" value) ; validated variable with trailing docstring
    - (def name \"docstring\" :- schema value) ; validated variable with docstring
    - (def name \"docstring\" value)           ; regular variable with docstring

   Metadata attached to the name symbol (reader ^{} or with-meta) is kept on
   :name so downstream expansion merges it onto the var. Unsupported shapes
   throw an informative ex-info."
  [args :- [s/Any]]
  (cond
    ;; (def sym :- schema "docstring" value)
    (validated-var-with-trailing-docstring? args)
    (let [[sym _arrow schema docstring value] args]
      {:kind         :validated-var
       :name         sym
       :sym-meta     (meta sym)
       :doc          docstring
       :schema       schema
       :schema-meta  (meta schema)
       :value        value})

    ;; (def sym "docstring" :- schema value)
    (validated-var-with-docstring? args)
    (let [[sym docstring _arrow schema value] args]
      {:kind         :validated-var
       :name         sym
       :sym-meta     (meta sym)
       :doc          docstring
       :schema       schema
       :schema-meta  (meta schema)
       :value        value})

    ;; (def sym :- schema value)
    (validated-var-form? args)
    (let [[sym _arrow schema value] args]
      {:kind         :validated-var
       :name         sym
       :sym-meta     (meta sym)
       :doc          nil
       :schema       schema
       :schema-meta  (meta schema)
       :value        value})

    ;; (def sym "docstring" schema)
    (schema-def-with-docstring? args)
    (let [[sym docstring schema] args]
      {:kind         :schema-def
       :name         sym
       :sym-meta     (meta sym)
       :doc          docstring
       :schema       schema
       :schema-meta  (meta schema)
       :value        nil})

    ;; (def sym "docstring" value)
    (regular-def-with-docstring? args)
    (let [[sym docstring value] args]
      {:kind         :regular-def
       :name         sym
       :sym-meta     (meta sym)
       :doc          docstring
       :schema       nil
       :schema-meta  nil
       :value        value})

    ;; (def sym schema)
    (schema-def-form? args)
    (let [[sym schema] args]
      {:kind         :schema-def
       :name         sym
       :sym-meta     (meta sym)
       :doc          nil
       :schema       schema
       :schema-meta  (meta schema)
       :value        nil})

    :else
    (let [arg-count (count args)
          msg (str "Invalid def syntax: got " arg-count " arguments.\n"
                   "Supported forms:\n"
                   "  (def name schema)                         ; Schema definition\n"
                   "  (def name \"docstring\" value)            ; Regular variable with docstring\n"
                   "  (def name :- schema value)                ; Validated variable\n"
                   "  (def name :- schema \"docstring\" value)  ; Validated variable with trailing docstring\n"
                   "  (def name \"docstring\" :- schema value)  ; Validated variable with docstring\n"
                   "Schema definitions with docstrings should use with-meta:\n"
                   "  (def UserSchema (with-meta {:id s/Int} {:doc \"A user schema\"}))\n"
                   "Provided: " (pr-str args))]
      (raise :def-macro/invalid-syntax
             msg
             {:args args
              :arg-count arg-count
              :expected "One of the supported def forms"}))))
