(ns schemallic.unit.internals.def-macro.registry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.internals.def-macro.registry :refer [get-schema store-schema]]
   [schemallic.unit.internals.aux.def-macro.registry :refer [reset-registry]]))

(deftest store-schema-test
  (testing "Basic storage and retrieval"
    (reset-registry)
    (let [schema {:a int?}]
      (store-schema 'Simple schema)
      (is (m/validate (get-schema 'Simple) {:a 42}))))

  (testing "Schema referencing another schema"
    (reset-registry)
    (store-schema 'Base {:x int?})
    (store-schema 'Derived {:y 'Base})
    (is (m/validate (get-schema 'Derived) {:y {:x 10}}))))

(deftest store-schema-edge-cases-test
  (doseq [[desc f] [["Overwrite schema"
                     (fn []
                       (reset-registry)
                       (store-schema 'Test {:x int?})
                       (store-schema 'Test {:y string?})
                       (is (m/validate (get-schema 'Test) {:y "ok"}))
                       (is (not (m/validate (get-schema 'Test) {:x 1}))))]

                    ["Circular references"
                     (fn []
                       (reset-registry)
                       (store-schema 'A {:b 'B})
                       (store-schema 'B {:a 'A})
                       (is (some? (get-schema 'A)))
                       (is (some? (get-schema 'B))))]

                    ["Nested references"
                     (fn []
                       (reset-registry)
                       (store-schema 'Level1 {:id int?})
                       (store-schema 'Level2 {:level1 'Level1 :name string?})
                       (store-schema 'Level3 {:level2 'Level2 :active boolean?})
                       (store-schema 'Root {:level3 'Level3 :metadata map?})
                       (is (m/validate (get-schema 'Root)
                                       {:level3 {:level2 {:level1 {:id 1} :name "test"} :active true}
                                        :metadata {}})))]]]
    (testing desc (f)))

  (doseq [[desc schema-f result-val]
          [["Multiple references to same schema"
            (fn []
              (reset-registry)
              (store-schema 'Shared {:value int?})
              (store-schema 'Container {:first 'Shared :second 'Shared}))
            {:first {:value 1} :second {:value 2}}]

           ["References in collections"
            (fn []
              (reset-registry)
              (store-schema 'Item {:name string?})
              (store-schema 'ItemList ['Item]))
            [{:name "item1"} {:name "item2"}]]]]
    (testing desc
      (let [schema-var (schema-f)]
        (is (m/validate schema-var result-val)))))

  (testing "Non-existent reference remains as symbol"
    (reset-registry)
    (let [s (store-schema 'WithMissing {:ref 'NonExistent :value int?})]
      (is (some? s))
      (is (some? (get-schema 'WithMissing)))))

  (testing "Complex nested structures"
    (reset-registry)
    (store-schema 'User {:id int? :name string?})
    (let [result (store-schema 'UserGroup {:users ['User] :admin 'User :metadata {:created inst?}})]
      (is (m/validate result {:users [{:id 1 :name "user1"}]
                              :admin {:id 2 :name "admin"}
                              :metadata {:created #inst "2025-01-25"}}))))

  (testing "Empty schema"
    (reset-registry)
    (let [result (store-schema 'Empty {})]
      (is (some? result))
      (is (= result (get-schema 'Empty))))))

(deftest get-schema-edge-cases-test
  (reset-registry)
  (testing "Non-existent schema returns nil"
    (is (nil? (get-schema 'DoesNotExist))))

  (testing "Multiple stores and retrieval"
    (doseq [[sym schema value] [['A {:x int?} {:x 1}]
                                ['B {:y string?} {:y "test"}]
                                ['C {:z boolean?} {:z true}]]]
      (store-schema sym schema)
      (is (m/validate (get-schema sym) value))))

  (testing "Schema retrieval returns same object"
    (reset-registry)
    (store-schema 'ReadOnly {:immutable int?})
    (let [s1 (get-schema 'ReadOnly)
          s2 (get-schema 'ReadOnly)]
      (is (= s1 s2))
      (is (identical? s1 s2)))))
