(ns schemallic.unit.internals.aux.defn-macro.check
  (:require
   [clojure.test :refer [is]])
  (:import
   [clojure.lang ExceptionInfo]))

(def registry
  (atom
   {'CustomMap [:map {:id 's/Int}]
    'CustomVector [:vector 's/Str]
    'CustomSet [:set 's/Keyword]
    'CustomEnum [:enum :red :green :blue]
    'CustomType [:custom "some-schema"]}))

(def arg-specs
  [{:name 'x :type 's/Int}
   {:name 'y :type 's/Str}
   {:name 'z :type 's/Bool}])

(def return-specs
  [{:name 'x :type 's/Int}
   {:name 'y :type 's/Str}])

(defn ok? [f] (is (nil? (f))))

(defn fail? [f] (is (thrown? ExceptionInfo (f))))
