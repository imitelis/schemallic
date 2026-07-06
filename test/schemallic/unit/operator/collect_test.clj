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
  (testing "Collects no keys"
    (is (= #{} (collect-required-keys* :string)))
    (is (= #{} (collect-required-keys* [:vector :int]))))

  (testing "Collects required keys"
    (is (= #{:name} (collect-required-keys* [:map [:name :string]])))
    (is (= #{:name :age} (collect-required-keys* [:map [:name :string] [:age :int]]))))

  (testing "Collects mixed required/optional keys"
    (is (= #{:name} (collect-required-keys* [:map [:name :string] [:age {:optional true} :int]]))))

  (testing "Collects nested maps"
    (is (= #{:user :name} (collect-required-keys* [:map [:user [:map [:name :string]]]])))))

(deftest collect-optional-keys*-test
  (testing "Collects no optional keys"
    (is (= #{} (collect-optional-keys* :string)))
    (is (= #{} (collect-optional-keys* [:map [:name :string]]))))

  (testing "Collects optional keys"
    (is (= #{:age} (collect-optional-keys* [:map [:age {:optional true} :int]])))
    (is (= #{:age :email} (collect-optional-keys* [:map [:name :string] [:age {:optional true} :int] [:email {:optional true} :string]])))))

(deftest collect-all-types*-test
  (testing "Collects leaf types"
    (is (= #{:string} (collect-all-types* :string)))
    (is (= #{:int} (collect-all-types* :int))))

  (testing "Collects vector schemas"
    (is (= #{:vector :int} (collect-all-types* [:vector :int])))
    (is (= #{:map :name :string} (collect-all-types* [:map [:name :string]]))))

  (testing "Collects ignores functions"
    (is (= #{:fn} (collect-all-types* [:fn string?]))))

  (testing "Collects ignores metadata maps"
    (is (= #{} (collect-all-types* {:optional true})))))

(deftest collect-leaf-types*-test
  (testing "Collects leaf types only"
    (is (= #{:string} (collect-leaf-types* :string)))
    (is (= #{:int} (collect-leaf-types* :int))))

  (testing "Collects excludes structural keywords"
    (is (= #{} (collect-leaf-types* :map))))

  (testing "Collects vector schemas"
    (is (= #{:int} (collect-leaf-types* [:vector :int])))
    (is (= #{:string} (collect-leaf-types* [:map [:name :string]]))))

  (testing "Collects ignores metadata"
    (is (= #{} (collect-leaf-types* {:optional true})))))

(deftest collect-type-counts*-test
  (testing "Collects leaf types"
    (is (= {:string 1} (collect-type-counts* :string)))
    (is (= {:int 1} (collect-type-counts* :int))))

  (testing "Collects excludes :map"
    (is (= {} (collect-type-counts* :map))))

  (testing "Collects vector schemas"
    (is (= {:int 1} (collect-type-counts* [:vector :int]))))

  (testing "Collects map-of with both key and value types"
    (is (= {:keyword 1, :int 1} (collect-type-counts* [:map-of :keyword :int]))))

  (testing "Collects tuple with multiple type keywords"
    (is (= {:int 1, :string 1, :boolean 1} (collect-type-counts* [:tuple :int :string :boolean]))))

  (testing "Collects or/and with multiple branches"
    (is (= {:int 1, :string 1} (collect-type-counts* [:or :int :string])))
    (is (= {:int 1, :string 1} (collect-type-counts* [:and :int :string]))))

  (testing "Collects maybe"
    (is (= {:int 1} (collect-type-counts* [:maybe :int]))))

  (testing "Collects set"
    (is (= {:int 1} (collect-type-counts* [:set :int]))))

  (testing "Collects map entries correctly, excluding key names"
    (is (= {:int 1, :string 1} (collect-type-counts* [:map [:id :int] [:name :string]])))
    (is (= {:int 1, :string 1} (collect-type-counts* [:map {:closed true} [:id :int] [:name :string]]))))

  (testing "Collects nested schemas"
    (is (= {:int 1, :string 1}
           (collect-type-counts* [:map [:user [:map [:id :int] [:name :string]]]]))))

  (testing "Collects complex schemas with multiple occurrences"
    (is (= {:int 3, :string 2}
           (collect-type-counts* [:map [:a :int] [:b :int] [:c :string]
                                  [:d [:tuple :int :string]]]))))

  (testing "Collects ignores metadata"
    (is (= {} (collect-type-counts* {:optional true})))))

(deftest collect-custom-fns*-test
  (testing "Collects no functions"
    (is (= #{} (collect-custom-fns* :string)))
    (is (= #{} (collect-custom-fns* [:map [:name :string]]))))

  (testing "Collects ignore bare functions"
    (is (= #{} (collect-custom-fns* string?))))

  (testing "Collects collect functions in :fn context"
    (let [custom-fn (fn [x] (> x 0))
          result (collect-custom-fns* [:fn custom-fn])]
      (is (= 1 (count result)))
      (is (fn? (first result)))))

  (testing "Collects collect functions in :and/:or context"
    (let [custom-fn (fn [x] (> x 0))
          result (collect-custom-fns* [:and :int custom-fn])]
      (is (= 1 (count result)))
      (is (fn? (first result)))))

  (testing "Collects recursive collection"
    (let [custom-fn1 (fn [x] (> x 0))
          custom-fn2 (fn [x] (< x 100))
          result (collect-custom-fns* [:map [:value [:and :int custom-fn1 custom-fn2]]])]
      (is (= 2 (count result))))))
