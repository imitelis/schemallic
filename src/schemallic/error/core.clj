(ns ^:no-doc schemallic.error.core
  "Internal error contract for Schemallic.

   Errors raised through `raise` are `ex-info` with ex-data containing a
   machine-readable `:code` plus module-specific context keys. Converter errors
   use `raise-trail-error`; retry paths may rethrow original errors. The
   human-readable message lives on the exception itself (`ex-info` message).

   ```clojure
   (try
     ...
     (catch clojure.lang.ExceptionInfo e
       (println (:code (ex-data e)))))
   ```"
  (:require
   [schema.core :as s]))

(s/defn raise :- nil
  "Throw an `ex-info` with standardized ex-data. Never returns.

   The data map always gets `:code` assoc'd in, so `(:code (ex-data e))`
   is guaranteed for errors raised here. `context` carries the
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