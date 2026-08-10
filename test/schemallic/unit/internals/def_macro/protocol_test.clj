(ns schemallic.unit.internals.def-macro.protocol-test
  (:require
   [clojure.test :refer [deftest is testing use-fixtures]]
   [clojure.walk :as walk]
   [malli.core :as m]
   [schemallic.converter.core]
   [schemallic.internals.def-macro.protocol :as p]
   [schemallic.internals.def-macro.registry]
   [schemallic.transforms.malli :refer [sym->key]]))

(defn make-custom-registry
  "A second SchemallicRegistry implementation backed by a plain atom.
   Serves as the protocol contract spec: it shares no code with
   SchemallicAtomRegistry yet must satisfy the same store / get-schema /
   resolve-symbols semantics."
  []
  (let [store (atom {})]
    (reify p/SchemallicRegistry
      (store [_this sym malli-schema]
        (swap! store assoc sym malli-schema)
        malli-schema)
      (get-schema [_this sym]
        (get @store sym))
      (resolve-symbols [_this s]
        (walk/postwalk
         (fn [v]
           (if (and (symbol? v) (contains? @store v))
             (get @store v)
             v))
         s)))))

(defn with-default-snapshot
  "Restore the default-registry atom after each test so swapped
   implementations never leak into other test namespaces."
  [f]
  (let [original @p/default-registry]
    (try
      (f)
      (finally
        (reset! p/default-registry original)))))

(use-fixtures :each with-default-snapshot)

(deftest default-registry-wiring-test
  (testing "default-registry is installed once registry.clj is loaded"
    (is (some? @p/default-registry))
    (is (satisfies? p/SchemallicRegistry @p/default-registry))))

(deftest store-schema-roundtrip-test
  (testing "store-schema converts, stores, and returns a validating malli schema"
    (let [reg @p/default-registry
          sym 'RoundTrip]
      (try
        (let [result (p/store-schema sym {:id int?})]
          (is (m/validate result {:id 1}))
          (is (m/validate (p/lookup-schema sym) {:id 1})))
        (is (= (p/lookup-schema sym) (p/get-schema reg sym)))
        (finally
          (swap! (:registry reg) dissoc (sym->key sym) sym))))))

(deftest wrapper-delegation-test
  (testing "lookup-schema and resolve-schema route through the default instance"
    (let [reg @p/default-registry
          sym 'DelegSym]
      (p/store-schema sym {:x int?})
      (try
        (is (= (p/lookup-schema sym) (p/get-schema reg sym)))
        (is (= (p/resolve-schema {:ref sym})
               (p/resolve-symbols reg {:ref sym})))
        (finally
          (swap! (:registry reg) dissoc (sym->key sym) sym))))))

(deftest custom-implementation-test
  (testing "wrappers dispatch to the installed implementation, not the record"
    (reset! p/default-registry (make-custom-registry))
    (p/store-schema 'User {:id int?})
    (is (m/validate (p/lookup-schema 'User) {:id 1}))
    (is (= (p/resolve-schema {:ref 'User})
           {:ref [:map {:closed true} [:id [:fn int?]]]}))))

(deftest implementation-swap-test
  (testing "swapping the default registry swaps wrapper behavior"
    (reset! p/default-registry
            (reify p/SchemallicRegistry
              (store [_ _ m] m)
              (get-schema [_ _] :sentinel)
              (resolve-symbols [_ s] s)))
    (is (= :sentinel (p/lookup-schema 'anything)))
    (is (= {:ref 'anything} (p/resolve-schema {:ref 'anything})))))

(deftest reset-default-registry-test
  (testing "reset-default-registry clears all entries from the default registry"
    (let [reg @p/default-registry
          snapshot @(:registry reg)]
      (try
        (p/store-schema 'ResetMe {:a int?})
        (is (some? (p/lookup-schema 'ResetMe)))
        (p/reset-default-registry)
        (is (nil? (p/lookup-schema 'ResetMe)))
        (finally
          (reset! (:registry reg) snapshot))))))
