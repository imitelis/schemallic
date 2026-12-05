(ns schemallic.unit.internals.aux.defn-macro.check
  (:require
   [clojure.test :refer [is]]
   [schemallic.internals.def-macro.registry :refer [->SchemallicAtomRegistry]])
  (:import
   [clojure.lang ExceptionInfo]))

(def registry
  (->SchemallicAtomRegistry
   (atom
    {'CustomMap [:map {:id 's/Int}]
     'CustomVector [:vector 's/Str]
     'CustomSet [:set 's/Keyword]
     'CustomEnum [:enum :red :green :blue]
     'CustomType [:custom "some-schema"]})))

(def arg-specs
  [{:name 'x :type 's/Int}
   {:name 'y :type 's/Str}
   {:name 'z :type 's/Bool}])

(def return-specs
  [{:name 'x :type 's/Int}
   {:name 'y :type 's/Str}])

(defn ok? [f] (is (nil? (f))))

(defn fail? [f] (is (thrown? ExceptionInfo (f))))

(defn validation-error-data [f]
  (try
    (f)
    nil
    (catch ExceptionInfo e
      (ex-data e))))
