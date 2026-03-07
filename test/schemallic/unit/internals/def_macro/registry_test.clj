(ns schemallic.unit.internals.def-macro.registry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.internals.def-macro.registry :refer [get-schema
                                                    store-schema]]))

(deftest store-schema-test
  (testing "Stores and returns a simple schema"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (let [schema {:a int?}
          result (store-schema 'Simple schema)]
      (is (m/validate result {:a 42}))
      (is (= result (get-schema 'Simple)))))

  (testing "Resolves references to other schemas"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'Base {:x int?})
    (let [schema {:y 'Base}
          result (store-schema 'Derived schema)]
      (is (some? (get-schema 'Derived)))
      (is (m/validate result {:y {:x 10}}))
      (is (= result (get-schema 'Derived))))))

(deftest store-schema-edge-cases-test
  (testing "Overwrites existing schema with same name"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'TestSchema {:x int?})
    (let [first-result (get-schema 'TestSchema)]
      (store-schema 'TestSchema {:y string?})
      (let [second-result (get-schema 'TestSchema)]
        (is (not= first-result second-result))
        (is (m/validate second-result {:y "test"}))
        (is (not (m/validate second-result {:x 42}))))))

  (testing "Handles circular references"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'A {:b 'B})
    (store-schema 'B {:a 'A})
    (let [schema-a (get-schema 'A)
          schema-b (get-schema 'B)]
      (is (some? schema-a))
      (is (some? schema-b))))

  (testing "Deep nested references"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'Level1 {:id int?})
    (store-schema 'Level2 {:level1 'Level1 :name string?})
    (store-schema 'Level3 {:level2 'Level2 :active boolean?})
    (let [result (store-schema 'Root {:level3 'Level3 :metadata map?})]
      (is (m/validate result {:level3 {:level2 {:level1 {:id 1} :name "test"} :active true} :metadata {}}))))

  (testing "Multiple references to same schema"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'Shared {:value int?})
    (let [result (store-schema 'Container {:first 'Shared :second 'Shared})]
      (is (m/validate result {:first {:value 1} :second {:value 2}}))))

  (testing "References in collections"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'Item {:name string?})
    (let [result (store-schema 'ItemList ['Item])]
      (is (m/validate result [{:name "item1"} {:name "item2"}]))))

  (testing "Non-existent reference remains as symbol"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (let [result (store-schema 'WithMissing {:ref 'NonExistent :value int?})]
      (is (some? result))
      (is (some? (get-schema 'WithMissing)))))

  (testing "Complex nested data structures"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'User {:id int? :name string?})
    (let [result (store-schema 'UserGroup {:users ['User] :admin 'User :metadata {:created inst?}})]
      (is (m/validate result {:users [{:id 1 :name "user1"}]
                              :admin {:id 2 :name "admin"}
                              :metadata {:created #inst "2025-01-25"}}))))

  (testing "Empty schemas"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (let [result (store-schema 'Empty {})]
      (is (some? result))
      (is (= result (get-schema 'Empty))))))

(deftest get-schema-edge-cases-test
  (testing "Returns nil for non-existent schema"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (is (nil? (get-schema 'DoesNotExist))))

  (testing "Returns correct schema after multiple stores"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'A {:x int?})
    (store-schema 'B {:y string?})
    (store-schema 'C {:z boolean?})
    (is (m/validate (get-schema 'A) {:x 1}))
    (is (m/validate (get-schema 'B) {:y "test"}))
    (is (m/validate (get-schema 'C) {:z true})))

  (testing "Schema retrieval is read-only"
    (reset! @(ns-resolve 'schemallic.internals.def-macro.registry 'inner-registry) {})
    (store-schema 'ReadOnly {:immutable int?})
    (let [retrieved1 (get-schema 'ReadOnly)
          retrieved2 (get-schema 'ReadOnly)]
      (is (= retrieved1 retrieved2))
      (is (identical? retrieved1 retrieved2)))))