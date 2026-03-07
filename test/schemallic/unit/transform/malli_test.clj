(ns schemallic.unit.transform.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.transform.malli :refer [branches->malli literal->malli
                                       primitives->malli]])
  (:import
   [java.io File]))

(deftest branches->malli-test
  (testing "Empty vector returns [:any]"
    (is (= (branches->malli []) [:any])))

  (testing "Single-element vector returns the element itself"
    (is (= (branches->malli [:int]) :int)))

  (testing "Multiple elements are combined into [:or ...]"
    (is (= (branches->malli [:int :string :boolean])
           [:or :int :string :boolean]))))

(deftest literal->malli-test
  (testing "Simple scalar literals"
    (is (= (literal->malli 42) [:= 42]))
    (is (= (literal->malli 3.14) [:= 3.14]))
    (is (= (literal->malli "hello") [:= "hello"]))
    (is (= (literal->malli true) [:= true]))
    (is (= (literal->malli false) [:= false]))
    (is (= (literal->malli :foo) [:= :foo]))
    (is (= (literal->malli 'bar) [:= 'bar])))

  (testing "Pure literal collections allowed"
    (doseq [v [[1 2 3]
               #{:x :y}
               '(1 2 3)
               ["hello" "world"]
               [1 "mixed" :types]]]
      (is (m/validate (literal->malli v) v))))

  (testing "Pure literal maps allowed"
    (let [test-map {:name "john" :age 30}]
      (is (m/validate (literal->malli test-map) test-map))))

  (testing "Unsupported types should throw"
    (is (thrown? Exception (literal->malli (File. "test"))))
    (is (thrown? Exception (literal->malli [1 (atom 2)])))
    (is (thrown? Exception (literal->malli {:a (fn [] 1)})))
    (is (thrown? Exception (literal->malli (atom 42))))
    (is (thrown? Exception (literal->malli (fn [x] (* x 2)))))))

(deftest primitives->malli-test
  (testing "Top-level single-element primitive should remain"
    (is (= (primitives->malli [:string])
           [:string])))

  (testing "Nested map value single-element primitive should unwrap"
    (is (= (primitives->malli [:map [:name [:string]]])
           [:map [:name :string]])))

  (testing "Nested maps deeper"
    (is (= (primitives->malli
            [:map [:user [:map [:id [:int]] [:name [:string]]]]])
           [:map [:user [:map [:id :int] [:name :string]]]])))

  (testing "Map-of unwrapping"
    (is (= (primitives->malli [:map-of :keyword [:string]])
           [:map-of :keyword :string])))

  (testing "Vector of primitives"
    (is (= (primitives->malli [:vector [:string]])
           [:vector :string])))

  (testing "Tuple with single-element primitives"
    (is (= (primitives->malli [:tuple [:int] [:boolean]])
           [:tuple :int :boolean])))

  (testing "Set of single-element primitives"
    (is (= (primitives->malli [:set [:int]])
           [:set :int])))

  (testing "Nested tuples and vectors"
    (is (= (primitives->malli
            [:vector [:tuple [:boolean] [:string]]])
           [:vector [:tuple :boolean :string]])))

  (testing "Maybe unwrapping"
    (is (= (primitives->malli [:maybe [:string]])
           [:maybe :string])))

  (testing "Or unwrapping"
    (is (= (primitives->malli [:or [:string] [:int]])
           [:or :string :int])))

  (testing "And unwrapping"
    (is (= (primitives->malli [:and [:string] [:int]])
           [:and :string :int])))

  (testing "Combination of nested structures"
    (is (= (primitives->malli
            [:map
             [:user [:map [:id [:int]] [:name [:string]]]]
             [:roles [:vector [:string]]]
             [:active [:maybe [:boolean]]]])
           [:map
            [:user [:map [:id :int] [:name :string]]]
            [:roles [:vector :string]]
            [:active [:maybe :boolean]]])))

  (testing "Optional keys with primitives"
    (is (= (primitives->malli [:map [:name {:optional true} [:string]]])
           [:map [:name {:optional true} :string]])))

  (testing "Optional keys with complex schemas"
    (is (= (primitives->malli
            [:map
             [:profile {:optional true} [:map [:age [:int]]]]
             [:settings {:optional true} [:vector [:string]]]])
           [:map
            [:profile {:optional true} [:map [:age :int]]]
            [:settings {:optional true} [:vector :string]]])))

  (testing "Nested map-of structures"
    (is (= (primitives->malli [:map-of :keyword [:map-of :string [:int]]])
           [:map-of :keyword [:map-of :string :int]])))

  (testing "Map-of with complex value schemas"
    (is (= (primitives->malli [:map-of :string [:map [:id [:int]] [:name [:string]]]])
           [:map-of :string [:map [:id :int] [:name :string]]])))

  (testing "Mixed optional and regular keys"
    (is (= (primitives->malli
            [:map
             [:required [:string]]
             [:optional {:optional true} [:boolean]]
             [:nested [:map [:deep [:int]]]]])
           [:map
            [:required :string]
            [:optional {:optional true} :boolean]
            [:nested [:map [:deep :int]]]])))

  (testing "Complex nested collections"
    (is (= (primitives->malli
            [:vector [:map
                      [:tags [:set [:string]]]
                      [:scores [:tuple [:int] [:double]]]]])
           [:vector [:map
                     [:tags [:set :string]]
                     [:scores [:tuple :int :double]]]])))

  (testing "Multiple levels of maybe nesting"
    (is (= (primitives->malli [:maybe [:maybe [:string]]])
           [:maybe [:maybe :string]])))

  (testing "Complex or/and combinations"
    (is (= (primitives->malli [:or [:and [:string] [:int]] [:maybe [:boolean]]])
           [:or [:and :string :int] [:maybe :boolean]])))

  (testing "Non-primitive single-element vectors should remain"
    (is (= (primitives->malli [:map [:multi-field [:and :string :int]]])
           [:map [:multi-field [:and :string :int]]]))

    (is (= (primitives->malli [:map [:any-field [:any]]])
           [:map [:any-field [:any]]]))

    (is (= (primitives->malli [:map [:literal-field ["not-a-keyword"]]])
           [:map [:literal-field ["not-a-keyword"]]])))

  (testing "Empty collections should remain unchanged"
    (is (= (primitives->malli [:map])
           [:map]))
    (is (= (primitives->malli [:vector])
           [:vector]))
    (is (= (primitives->malli [:or])
           [:or])))

  (testing "Preserve metadata on non-optional entries"
    (is (= (primitives->malli [:map [:name {:min 1} [:string]]])
           [:map [:name {:min 1} :string]])))

  (testing "Mixed metadata with optional keys"
    (is (= (primitives->malli
            [:map
             [:required {:min 1} [:string]]
             [:optional {:optional true :max 10} [:int]]])
           [:map
            [:required {:min 1} :string]
            [:optional {:optional true :max 10} :int]])))

  (testing "Deeply nested optional structures"
    (is (= (primitives->malli
            [:map
             [:level1 {:optional true}
              [:map
               [:level2 {:optional true}
                [:map
                 [:level3 [:string]]]]]]])
           [:map
            [:level1 {:optional true}
             [:map
              [:level2 {:optional true}
               [:map
                [:level3 :string]]]]]])))

  (testing "Top-level schemas remain wrapped (regression test)"
    (is (= (primitives->malli [:string]) [:string]))
    (is (= (primitives->malli [:int]) [:int]))
    (is (= (primitives->malli [:boolean]) [:boolean])))

  (testing "Schema primitives in sets should throw"
    (is (thrown? Exception (literal->malli #{s/Str s/Int})))
    (is (thrown? Exception (literal->malli #{s/Bool})))
    (is (thrown? Exception (literal->malli #{s/Uuid s/Inst}))))

  (testing "Schema wrapper objects in sets should throw"
    (is (thrown? Exception (literal->malli #{(s/maybe s/Str)})))
    (is (thrown? Exception (literal->malli #{(s/pred string?)})))
    (is (thrown? Exception (literal->malli #{(s/constrained s/Int pos?)}))))

  (testing "Mixed Schema objects and literals in sets should throw"
    (is (thrown? Exception (literal->malli #{s/Str :literal})))
    (is (thrown? Exception (literal->malli #{:admin (s/maybe s/Bool)}))))

  (testing "Pure literal single-element sets work"
    (is (= (literal->malli #{:admin}) [:= #{:admin}]))
    (is (= (literal->malli #{42}) [:= #{42}]))
    (is (= (literal->malli #{"default"}) [:= #{"default"}])))

  (testing "Pure literal multi-element sets work"
    (let [test-set #{:admin :user :guest}]
      (is (m/validate (literal->malli test-set) test-set))
      (is (not (m/validate (literal->malli test-set) #{:admin :hacker})))))

  (testing "Map literals use function predicates to avoid property conflicts"
    (let [test-map {:name "john" :age 30}
          schema (literal->malli test-map)]
      (is (= (first schema) :fn))
      (is (fn? (second schema)))
      (is (m/validate schema test-map))
      (is (not (m/validate schema {:name "jane" :age 30})))))

  (testing "Nested literal collections"
    (let [nested-data [{:users #{:admin :user}} {:roles ["read" "write"]}]]
      (is (m/validate (literal->malli nested-data) nested-data))))

  (testing "Empty collections as literals"
    (is (= (literal->malli []) [:= []]))
    (let [schema (literal->malli {})]
      (is (= (first schema) :fn))
      (is (fn? (second schema)))
      (is (m/validate schema {}))
      (is (not (m/validate schema {:a 1}))))
    (is (= (literal->malli #{}) [:= #{}])))

  (testing "Complex literal structures"
    (let [complex-literal {:config {:env "prod" :features #{:auth :logging}}
                           :endpoints ["/api/users" "/api/orders"]}]
      (is (m/validate (literal->malli complex-literal) complex-literal))))

  (testing "Edge case: schemas that look like primitives but aren't"
    (is (= (primitives->malli [:map [:weird-key ["not-a-primitive-keyword"]]])
           [:map [:weird-key ["not-a-primitive-keyword"]]])))

  (testing "Regression: ensure map-of doesn't over-unwrap"
    (is (= (primitives->malli [:map-of :keyword [:string]])
           [:map-of :keyword :string]))
    (is (not= (primitives->malli [:map-of :keyword [:string]])
              [:map-of :keyword [:string]])))

  (testing "Real-world complex schema"
    (is (= (primitives->malli
            [:map
             [:id [:int]]
             [:profile [:map
                        [:name [:string]]
                        [:avatar {:optional true} [:string]]]]
             [:settings {:optional true}
              [:map
               [:theme [:string]]
               [:notifications {:optional true} [:boolean]]
               [:privacy {:optional true} [:map-of :keyword [:boolean]]]]]
             [:social {:optional true} [:vector [:maybe [:string]]]]])
           [:map
            [:id :int]
            [:profile [:map
                       [:name :string]
                       [:avatar {:optional true} :string]]]
            [:settings {:optional true}
             [:map
              [:theme :string]
              [:notifications {:optional true} :boolean]
              [:privacy {:optional true} [:map-of :keyword :boolean]]]]
            [:social {:optional true} [:vector [:maybe :string]]]]))))