(ns schemallic.unit.internals.aux.def-macro.expand)

(defn eval-form [form]
  (binding [*ns* *ns*]
    (eval `(do
             (require '[schema.core :as ~'s])
             (require '[malli.core :as ~'m])
             (require '[schemallic.converter.core :refer [~'schema->malli]])
             (require '[schemallic.internals.def-macro.error :refer [~'format-validation-error]])
             ~form))))
