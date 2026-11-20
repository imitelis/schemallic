(ns schemallic.unit.operator.collect-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.operator.collect :refer [collect-all-types*
                                        collect-custom-fns*
                                        collect-leaf-types*
                                        collect-optional-keys*
                                        collect-required-keys*
                                        collect-type-counts*]]))

(deftest collect-required-keys*-test
  (testing "collects no keys"
    (is (= #{} (collect-required-keys* :string)))
    (is (= #{} (collect-required-keys* [:vector :int]))))

  (testing "collects required keys"
    (is (= #{:name} (collect-required-keys* [:map [:name :string]])))
    (is (= #{:name :age} (collect-required-keys* [:map [:name :string] [:age :int]])))))

(deftest collect-required-keys*-mixed-optionality-test
  (testing "collects mixed required/optional keys"
    (is (= #{:name} (collect-required-keys* [:map [:name :string] [:age {:optional true} :int]])))))

(deftest collect-required-keys*-nested-maps-test
  (testing "collects nested maps"
    (is (= #{:user :name} (collect-required-keys* [:map [:user [:map [:name :string]]]])))))

(deftest collect-entry-optionality-test
  (testing "three-element entries with other props remain required"
    (let [schema [:map [:a {:description "age"} :int] [:b {:optional true} :string]]]
      (is (= #{:a} (collect-required-keys* schema)))
      (is (= #{:b} (collect-optional-keys* schema))))))

(deftest collect-optional-keys*-test
  (testing "collects no optional keys"
    (is (= #{} (collect-optional-keys* :string)))
    (is (= #{} (collect-optional-keys* [:map [:name :string]]))))

  (testing "collects optional keys"
    (is (= #{:age} (collect-optional-keys* [:map [:age {:optional true} :int]])))
    (is (= #{:age :email} (collect-optional-keys* [:map [:name :string] [:age {:optional true} :int] [:email {:optional true} :string]])))))

(deftest collect-all-types*-test
  (testing "collects leaf types"
    (is (= #{:string} (collect-all-types* :string)))
    (is (= #{:int} (collect-all-types* :int))))

  (testing "collects vector schemas"
    (is (= #{:vector :int} (collect-all-types* [:vector :int])))
    (is (= #{:map :name :string} (collect-all-types* [:map [:name :string]])))))

(deftest collect-all-types*-ignores-functions-test
  (testing "collects ignores functions"
    (is (= #{:fn} (collect-all-types* [:fn string?])))))

(deftest collect-all-types*-ignores-metadata-test
  (testing "collects ignores metadata maps"
    (is (= #{} (collect-all-types* {:optional true})))))

(deftest collect-all-types*-or-schema-test
  (testing "collects types across :or branches"
    (is (= #{:or :int :string} (collect-all-types* [:or :int :string])))))

(deftest collect-leaf-types*-test
  (testing "collects leaf types only"
    (is (= #{:string} (collect-leaf-types* :string)))
    (is (= #{:int} (collect-leaf-types* :int))))

  (testing "collects vector schemas"
    (is (= #{:int} (collect-leaf-types* [:vector :int])))
    (is (= #{:string} (collect-leaf-types* [:map [:name :string]]))))

  (testing "collects ignores metadata"
    (is (= #{} (collect-leaf-types* {:optional true})))))

(deftest collect-leaf-types*-structural-keywords-test
  (testing "collects excludes structural keywords"
    (is (= #{} (collect-leaf-types* :map)))))

(deftest collect-type-counts*-test
  (testing "collects leaf types"
    (is (= {:string 1} (collect-type-counts* :string)))
    (is (= {:int 1} (collect-type-counts* :int))))

  (testing "collects excludes :map"
    (is (= {} (collect-type-counts* :map))))

  (testing "collects vector schemas"
    (is (= {:int 1} (collect-type-counts* [:vector :int]))))

  (testing "collects map-of with both key and value types"
    (is (= {:keyword 1, :int 1} (collect-type-counts* [:map-of :keyword :int]))))

  (testing "collects tuple with multiple type keywords"
    (is (= {:int 1, :string 1, :boolean 1} (collect-type-counts* [:tuple :int :string :boolean]))))

  (testing "collects or/and with multiple branches"
    (is (= {:int 1, :string 1} (collect-type-counts* [:or :int :string])))
    (is (= {:int 1, :string 1} (collect-type-counts* [:and :int :string]))))

  (testing "collects maybe"
    (is (= {:int 1} (collect-type-counts* [:maybe :int]))))

  (testing "collects set"
    (is (= {:int 1} (collect-type-counts* [:set :int]))))

  (testing "collects map entries correctly, excluding key names"
    (is (= {:int 1, :string 1} (collect-type-counts* [:map [:id :int] [:name :string]])))
    (is (= {:int 1, :string 1} (collect-type-counts* [:map {:closed true} [:id :int] [:name :string]]))))

  (testing "collects complex schemas with multiple occurrences"
    (is (= {:int 3, :string 2}
           (collect-type-counts* [:map [:a :int] [:b :int] [:c :string]
                                  [:d [:tuple :int :string]]]))))

  (testing "collects ignores metadata"
    (is (= {} (collect-type-counts* {:optional true})))))

(deftest collect-type-counts*-nested-schemas-test
  (testing "collects nested schemas"
    (is (= {:int 1, :string 1}
           (collect-type-counts* [:map [:user [:map [:id :int] [:name :string]]]])))))

(deftest collect-custom-fns*-test
  (testing "collects no functions"
    (is (= #{} (collect-custom-fns* :string)))
    (is (= #{} (collect-custom-fns* [:map [:name :string]]))))

  (testing "collects collect functions in :fn context"
    (let [custom-fn (fn [x] (> x 0))
          result (collect-custom-fns* [:fn custom-fn])]
      (is (= 1 (count result)))
      (is (fn? (first result)))))

  (testing "collects collect functions in :and/:or context"
    (let [custom-fn (fn [x] (> x 0))
          result (collect-custom-fns* [:and :int custom-fn])]
      (is (= 1 (count result)))
      (is (fn? (first result))))))

(deftest collect-custom-fns*-bare-functions-test
  (testing "collects ignore bare functions"
    (is (= #{} (collect-custom-fns* string?)))))

(deftest collect-custom-fns*-recursive-test
  (testing "collects recursive collection"
    (let [custom-fn1 (fn [x] (> x 0))
          custom-fn2 (fn [x] (< x 100))
          result (collect-custom-fns* [:map [:value [:and :int custom-fn1 custom-fn2]]])]
      (is (= 2 (count result))))))

(deftest collect-custom-fns*-or-context-test
  (testing "collects functions in :or context"
    (is (= #{even?} (collect-custom-fns* [:or :int even?])))))
