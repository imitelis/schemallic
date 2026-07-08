(ns schemallic.unit.internals.def-macro.registry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.internals.def-macro.registry :refer [get-schema resolve-schema store-schema]]
   [schemallic.unit.internals.aux.def-macro.registry :refer [reset-registry]]))

(deftest resolve-schema-test
  (testing "Resolves direct schema references"
    (reset-registry)
    (store-schema 'simple {:a int?})
    (let [schema {:ref 'simple}]
      (is (= (resolve-schema schema)
             {:ref [:map {:closed true} [:a [:fn int?]]]})
          "Direct schema references should be resolved")))

  (testing "Resolves nested schema references"
    (reset-registry)
    (store-schema 'base {:x int?})
    (store-schema 'nested {:y 'base})
    (let [schema {:z 'nested}]
      (is (= (resolve-schema schema) {:z [:map {:closed true} [:y [:map {:closed true} [:x [:fn int?]]]]]}))
      "Nested schema references should be resolved"))

  (testing "Handles circular references"
    (reset-registry)
    (store-schema 's1 {:b 's2})
    (store-schema 's2 {:a 's1})
    (let [schema {:c 's1}]
      (is (= (resolve-schema schema)
             {:c [:map {:closed true} [:b [:= 's2]]]}))
      "Circular references should not cause infinite loops"))

  (testing "Leaves non-existent references as symbols"
    (reset-registry)
    (store-schema 'existing {:x int?})
    (let [schema {:ref 'non-existent :valid 'existing}]
      (is (= (resolve-schema schema)
             {:ref 'non-existent, :valid [:map {:closed true} [:x [:fn int?]]]})
          "Non-existent references should remain as symbols")))

  (testing "Handles complex nested structures"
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
  (testing "Basic storage and retrieval"
    (reset-registry)
    (let [s {:a int?}]
      (store-schema 'simple s)
      (is (m/validate (get-schema 'simple) {:a 42}))))

  (testing "Schema referencing another schema"
    (reset-registry)
    (store-schema 'base {:x int?})
    (store-schema 'derived {:y 'base})
    (is (m/validate (get-schema 'derived) {:y {:x 10}}))))

(deftest store-schema-edge-cases-test
  (doseq [[desc f] [["Overwrite schema"
                     (fn []
                       (reset-registry)
                       (store-schema 'test {:x int?})
                       (store-schema 'test {:y string?})
                       (is (m/validate (get-schema 'test) {:y "ok"}))
                       (is (not (m/validate (get-schema 'test) {:x 1}))))]

                    ["Circular references"
                     (fn []
                       (reset-registry)
                       (store-schema 's1 {:b 's2})
                       (store-schema 's2 {:a 's1})
                       (is (some? (get-schema 's1)))
                       (is (some? (get-schema 's2))))]

                    ["Nested references"
                     (fn []
                       (reset-registry)
                       (store-schema 'lvl1 {:id int?})
                       (store-schema 'lvl2 {:level1 'lvl1 :name string?})
                       (store-schema 'lvl3 {:level2 'lvl2 :active boolean?})
                       (store-schema 'root {:level3 'lvl3 :metadata map?})
                       (is (m/validate (get-schema 'root)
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

  (testing "Non-existent reference remains as symbol"
    (reset-registry)
    (let [s (store-schema 'with-missing {:ref 'non-existent :value int?})]
      (is (some? s))
      (is (some? (get-schema 'with-missing)))))

  (testing "Complex nested structures"
    (reset-registry)
    (store-schema 'user {:id int? :name string?})
    (let [result (store-schema 'user-group {:users ['user] :admin 'user :metadata {:created inst?}})]
      (is (m/validate result {:users [{:id 1 :name "user1"}]
                              :admin {:id 2 :name "admin"}
                              :metadata {:created #inst "2025-01-25"}}))))

  (testing "Empty schema"
    (reset-registry)
    (let [result (store-schema 'empty {})]
      (is (some? result))
      (is (= result (get-schema 'empty))))))

(deftest get-schema-edge-cases-test
  (reset-registry)
  (testing "Non-existent schema returns nil"
    (is (nil? (get-schema 'does-not-exist))))

  (testing "Multiple stores and retrieval"
    (doseq [[sym schema value] [['s1 {:x int?} {:x 1}]
                                ['s2 {:y string?} {:y "test"}]
                                ['s3 {:z boolean?} {:z true}]]]
      (store-schema sym schema)
      (is (m/validate (get-schema sym) value))))

  (testing "Schema retrieval returns same object"
    (reset-registry)
    (store-schema 'read-only {:immutable int?})
    (let [s1 (get-schema 'read-only)
          s2 (get-schema 'read-only)]
      (is (= s1 s2))
      (is (identical? s1 s2)))))
