(ns schemallic.unit.internals.def-macro.registry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core]
   [schemallic.internals.def-macro.protocol :refer [default-registry get-schema lookup-schema
                                                    reset-default-registry resolve-schema
                                                    resolve-symbols store store-schema]]
   [schemallic.internals.def-macro.registry :refer [->SchemallicAtomRegistry]]
   [schemallic.unit.internals.aux.def-macro.registry :refer [reset-registry with-ns]])
  (:import
   [schemallic.internals.def_macro.registry SchemallicAtomRegistry]))

(deftest default-registry-wiring-test
  (testing "default-registry is wired to the SchemallicAtomRegistry"
    (is (some? @default-registry))
    (is (instance? SchemallicAtomRegistry @default-registry))))

(deftest reset-default-registry-test
  (let [reg @default-registry
        snapshot @(:registry reg)]
    (try
      (store-schema 'ResetSym {:a int?})
      (is (some? (lookup-schema 'ResetSym)))
      (reset-default-registry)
      (is (nil? (lookup-schema 'ResetSym)))
      (finally
        (reset! (:registry reg) snapshot)))))

(deftest resolve-schema-test
  (testing "resolves direct schema references"
    (reset-registry)
    (store-schema 'simple {:a int?})
    (let [schema {:ref 'simple}]
      (is (= (resolve-schema schema)
             {:ref [:map {:closed true} [:a [:fn int?]]]})
          "Direct schema references should be resolved")))

  (testing "resolves nested schema references"
    (reset-registry)
    (store-schema 'base {:x int?})
    (store-schema 'nested {:y 'base})
    (let [schema {:z 'nested}]
      (is (= (resolve-schema schema) {:z [:map {:closed true} [:y [:map {:closed true} [:x [:fn int?]]]]]}))
      "Nested schema references should be resolved"))

  (testing "handles circular references"
    (reset-registry)
    (store-schema 's1 {:b 's2})
    (store-schema 's2 {:a 's1})
    (let [schema {:c 's1}]
      (is (= (resolve-schema schema)
             {:c [:map {:closed true} [:b [:= 's2]]]}))
      "Circular references should not cause infinite loops"))

  (testing "leaves non-existent references as symbols"
    (reset-registry)
    (store-schema 'existing {:x int?})
    (let [schema {:ref 'non-existent :valid 'existing}]
      (is (= (resolve-schema schema)
             {:ref 'non-existent, :valid [:map {:closed true} [:x [:fn int?]]]})
          "Non-existent references should remain as symbols")))

  (testing "handles complex nested structures"
    (reset-registry)
    (store-schema 'user {:id int? :name string?})
    (store-schema 'group {:users ['user] :admin 'user})
    (let [schema {:group 'group}]
      (is (= (resolve-schema schema)
             {:group [:map {:closed true}
                      [:users [:vector [:map {:closed true}
                                        [:id [:fn int?]]
                                        [:name [:fn string?]]]]]
                      [:admin [:map {:closed true}
                               [:id [:fn int?]]
                               [:name [:fn string?]]]]]})
          "Complex nested structures should be resolved correctly"))))

(deftest store-schema-test
  (testing "basic storage and retrieval"
    (reset-registry)
    (let [s {:a int?}]
      (store-schema 'simple s)
      (is (m/validate (lookup-schema 'simple) {:a 42}))))

  (testing "schema referencing another schema"
    (reset-registry)
    (store-schema 'base {:x int?})
    (store-schema 'derived {:y 'base})
    (is (m/validate (lookup-schema 'derived) {:y {:x 10}}))))

(deftest store-schema-edge-cases-test
  (doseq [[desc f] [["Overwrite schema"
                     (fn []
                       (reset-registry)
                       (store-schema 'test {:x int?})
                       (store-schema 'test {:y string?})
                       (is (m/validate (lookup-schema 'test) {:y "ok"}))
                       (is (not (m/validate (lookup-schema 'test) {:x 1}))))]

                    ["Circular references"
                     (fn []
                       (reset-registry)
                       (store-schema 's1 {:b 's2})
                       (store-schema 's2 {:a 's1})
                       (is (some? (lookup-schema 's1)))
                       (is (some? (lookup-schema 's2))))]

                    ["Nested references"
                     (fn []
                       (reset-registry)
                       (store-schema 'lvl1 {:id int?})
                       (store-schema 'lvl2 {:level1 'lvl1 :name string?})
                       (store-schema 'lvl3 {:level2 'lvl2 :active boolean?})
                       (store-schema 'root {:level3 'lvl3 :metadata map?})
                       (is (m/validate (lookup-schema 'root)
                                       {:level3 {:level2 {:level1 {:id 1} :name "test"} :active true}
                                        :metadata {}})))]]]
    (testing desc (f)))

  (doseq [[desc schema-f result-val]
          [["Multiple references to same schema"
            (fn []
              (reset-registry)
              (store-schema 'shared {:value int?})
              (store-schema 'container {:first 'shared :second 'shared}))
            {:first {:value 1} :second {:value 2}}]

           ["References in collections"
            (fn []
              (reset-registry)
              (store-schema 'item {:name string?})
              (store-schema 'item-list ['item]))
            [{:name "item1"} {:name "item2"}]]]]
    (testing desc
      (let [schema-var (schema-f)]
        (is (m/validate schema-var result-val)))))

  (testing "non-existent reference remains as symbol"
    (reset-registry)
    (let [s (store-schema 'with-missing {:ref 'non-existent :value int?})]
      (is (some? s))
      (is (some? (lookup-schema 'with-missing)))))

  (testing "complex nested structures"
    (reset-registry)
    (store-schema 'user {:id int? :name string?})
    (let [result (store-schema 'user-group {:users ['user] :admin 'user :metadata {:created inst?}})]
      (is (m/validate result {:users [{:id 1 :name "user1"}]
                              :admin {:id 2 :name "admin"}
                              :metadata {:created #inst "2025-01-25"}}))))

  (testing "empty schema"
    (reset-registry)
    (let [result (store-schema 'empty {})]
      (is (some? result))
      (is (= result (lookup-schema 'empty))))))

(deftest lookup-schema-edge-cases-test
  (reset-registry)
  (testing "non-existent schema returns nil"
    (is (nil? (lookup-schema 'does-not-exist))))

  (testing "multiple stores and retrieval"
    (doseq [[sym schema value] [['s1 {:x int?} {:x 1}]
                                ['s2 {:y string?} {:y "test"}]
                                ['s3 {:z boolean?} {:z true}]]]
      (store-schema sym schema)
      (is (m/validate (lookup-schema sym) value))))

  (testing "schema retrieval returns same object"
    (reset-registry)
    (store-schema 'read-only {:immutable int?})
    (let [s1 (lookup-schema 'read-only)
          s2 (lookup-schema 'read-only)]
      (is (= s1 s2))
      (is (identical? s1 s2)))))

(deftest protocol-methods-test
  (testing "store returns the stored schema"
    (let [reg (->SchemallicAtomRegistry (atom {}))
          result (store reg 'foo {:a int?})]
      (is (= result {:a int?})
          "store should return the value that was stored")))

  (testing "get-schema returns nil for missing keys"
    (let [reg (->SchemallicAtomRegistry (atom {}))]
      (is (nil? (get-schema reg 'missing))
          "get-schema should return nil for non-existent symbol")))

  (testing "get-schema returns stored value"
    (let [reg (->SchemallicAtomRegistry (atom {}))]
      (store reg 'user {:id int?})
      (is (= (get-schema reg 'user) {:id int?})
          "get-schema should return the stored value")))

  (testing "resolve-symbols replaces symbols with stored schemas"
    (let [reg (->SchemallicAtomRegistry (atom {}))]
      (store reg 'base {:x int?})
      (is (= (resolve-symbols reg {:ref 'base})
             {:ref {:x int?}})
          "resolve-symbols should replace known symbols")))

  (testing "resolve-symbols leaves unknown symbols as-is"
    (let [reg (->SchemallicAtomRegistry (atom {}))]
      (is (= (resolve-symbols reg {:ref 'unknown})
             {:ref 'unknown})
          "resolve-symbols should leave unknown symbols untouched")))

  (testing "store overwrites previous value"
    (let [reg (->SchemallicAtomRegistry (atom {}))]
      (store reg 'x {:a int?})
      (store reg 'x {:b string?})
      (is (= (get-schema reg 'x) {:b string?})
          "store should overwrite existing entries")))

  (testing "store returns same object each time"
    (let [reg (->SchemallicAtomRegistry (atom {}))
          r1 (store reg 'y {:z int?})
          r2 (get-schema reg 'y)]
      (is (identical? r1 r2)
          "Stored and retrieved should be identical"))))

(deftest namespace-qualified-keys-test
  (testing "same bare name in two namespaces resolves independently"
    (reset-registry)
    (with-ns 'alpha.ns #(store-schema 'User {:id int?}))
    (with-ns 'beta.ns  #(store-schema 'User {:name string?}))
    (with-ns 'alpha.ns
      #(is (= (resolve-schema {:ref 'User})
              {:ref [:map {:closed true} [:id [:fn int?]]]})))
    (with-ns 'beta.ns
      #(is (= (resolve-schema {:ref 'User})
              {:ref [:map {:closed true} [:name [:fn string?]]]}))))

  (testing "load-order swap does not cross-contaminate same-ns references"
    (reset-registry)
    (with-ns 'alpha.ns #(store-schema 'User {:id int?}))
    (with-ns 'beta.ns  #(store-schema 'User {:name string?}))
    ;; alpha.ns re-defines or converts a dependent schema AFTER beta.ns loaded;
    ;; it must still resolve to alpha.ns's own User, not beta.ns's.
    (with-ns 'alpha.ns
      #(let [profile (store-schema 'Profile {:user 'User})]
         (is (= profile
                [:map {:closed true} [:user [:map {:closed true} [:id [:fn int?]]]]])))))

  (testing "lookup-schema prefers the defining namespace's entry"
    (reset-registry)
    (with-ns 'alpha.ns #(store-schema 'User {:id int?}))
    (with-ns 'beta.ns  #(store-schema 'User {:name string?}))
    (with-ns 'alpha.ns
      #(do (is (m/validate (lookup-schema 'User) {:id 1}))
           (is (not (m/validate (lookup-schema 'User) {:name "x"})))))
    (with-ns 'beta.ns
      #(do (is (m/validate (lookup-schema 'User) {:name "x"}))
           (is (not (m/validate (lookup-schema 'User) {:id 1}))))))

  (testing "cross-namespace bare reference falls back to the last registered definition"
    (reset-registry)
    (with-ns 'alpha.ns #(store-schema 'User {:id int?}))
    (with-ns 'beta.ns  #(store-schema 'User {:name string?}))
    (with-ns 'gamma.ns
      #(is (= (resolve-schema {:ref 'User})
              {:ref [:map {:closed true} [:name [:fn string?]]]}))))

  (testing "already-qualified symbols are stored unchanged"
    (reset-registry)
    (store-schema 'qualified/User {:id int?})
    (is (some? (lookup-schema 'qualified/User)))
    (is (= (resolve-schema {:ref 'qualified/User})
           {:ref [:map {:closed true} [:id [:fn int?]]]}))))

(deftest store-schema-edge-cases-nil-test
  (testing "storing nil schema converts to [:nil]"
    (reset-registry)
    (store-schema 'nil-val nil)
    (is (= (lookup-schema 'nil-val) [:nil])
        "nil schema should be stored as [:nil]"))

  (testing "storing with nil symbol"
    (reset-registry)
    (let [result (store-schema nil {:a int?})]
      (is (some? result)
          "store-schema should handle nil symbol without throwing"))))
