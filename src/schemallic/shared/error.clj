(ns ^:no-doc schemallic.shared.error
  "Shared error contract for Schemallic.

   Every error thrown by the library uses `raise`, which guarantees the
   exception's ex-data conforms to `schemallic.types.schema/SErrorData`:
   a keyword map that always contains a machine-readable :code plus any
   module-specific context keys. The human-readable message lives on the
   exception itself (ex-info message).

   (try
     ...
     (catch clojure.lang.ExceptionInfo e
       (println (:code (ex-data e)))))"
  (:require
   [schema.core :as s]))

(s/defn raise :- s/Any
  "Throw an `ex-info` with standardized ex-data.

   The data map always gets `:code` assoc'd in, so `(:code (ex-data e))`
   is guaranteed for every Schemallic error. `context` carries the
   module-specific keys (e.g. `{:schema s}`), and `cause` optionally
   wraps the original exception."
  ([code :- s/Keyword
    msg :- s/Str]
   (raise code msg {}))
  ([code :- s/Keyword
    msg :- s/Str
    context :- {s/Keyword s/Any}]
   (throw (ex-info msg (assoc context :code code))))
  ([code :- s/Keyword
    msg :- s/Str
    context :- {s/Keyword s/Any}
    cause :- s/Any]
   (throw (ex-info msg (assoc context :code code) cause))))
