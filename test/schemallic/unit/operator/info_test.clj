(ns schemallic.unit.operator.info-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.operator.info :refer [collect-custom-fns* collect-leaf-types* collect-nested-maps-count* collect-optional-keys*
                                     collect-required-keys* collect-type-counts*
                                     collect-types* max-depth* node-count*
                                     schema-closed? schema-has-fn? schema-info
                                     schema-valid?]]))

(deftest schema-valid?-test
  (testing "valid schemas"
    (is (schema-valid? :string))
    (is (schema-valid? [:map [:name :string]]))
    (is (schema-valid? [:vector :int]))
    (is (schema-valid? [:enum "a" "b" "c"])))

  (testing "invalid schemas"
    (is (not (schema-valid? [:invalid-type])))
    (is (not (schema-valid? [:map [:name]]))) ; incomplete field definition
    (is (not (schema-valid? "not-a-schema")))))

(deftest schema-closed?-test
  (testing "closed map schemas"
    (is (schema-closed? [:map {:closed true} [:name :string]]))
    (is (schema-closed? [:map {:closed true}])))

  (testing "open map schemas"
    (is (not (schema-closed? [:map [:name :string]])))
    (is (not (schema-closed? [:map {} [:name :string]])))
    (is (not (schema-closed? [:map {:closed false} [:name :string]]))))

  (testing "non-map schemas"
    (is (not (schema-closed? :string)))
    (is (not (schema-closed? [:vector :int])))))

(deftest node-count*-test
  (testing "leaf nodes"
    (is (= 1 (node-count* :string)))
    (is (= 1 (node-count* :int)))
    (is (= 1 (node-count* 42))))

  (testing "simple vector schemas"
    (is (= 1 (node-count* [:string])))
    (is (= 2 (node-count* [:vector :int]))))

  (testing "map schemas"
    (is (= 3 (node-count* [:map [:name :string]])))
    (is (= 5 (node-count* [:map [:name :string] [:age :int]]))))

  (testing "nested schemas"
    (is (= 5 (node-count* [:map [:user [:map [:name :string]]]]))))

  (testing "map properties"
    (is (= 1 (node-count* {:optional true})))
    (is (= 1 (node-count* {:min 5})))))

(deftest max-depth*-test
  (testing "leaf nodes"
    (is (= 1 (max-depth* :string)))
    (is (= 1 (max-depth* :int))))

  (testing "simple vector schemas"
    (is (= 2 (max-depth* [:vector :int])))
    (is (= 1 (max-depth* [:string]))))

  (testing "map schemas"
    (is (= 3 (max-depth* [:map [:name :string]]))))

  (testing "nested schemas"
    (is (= 5 (max-depth* [:map [:user [:map [:name :string]]]]))))

  (testing "map properties"
    (is (= 1 (max-depth* {:optional true})))))

(deftest collect-nested-maps-count*-test
  (testing "no maps"
    (is (= 0 (collect-nested-maps-count* :string)))
    (is (= 0 (collect-nested-maps-count* [:vector :int]))))

  (testing "single map"
    (is (= 1 (collect-nested-maps-count* [:map [:name :string]]))))

  (testing "nested maps"
    (is (= 2 (collect-nested-maps-count* [:map [:user [:map [:name :string]]]])))
    (is (= 1 (collect-nested-maps-count* [:vector [:map [:id :int]]]))))

  (testing "map properties"
    (is (= 0 (collect-nested-maps-count* {:optional true})))))

(deftest collect-required-keys*-test
  (testing "no keys"
    (is (= #{} (collect-required-keys* :string)))
    (is (= #{} (collect-required-keys* [:vector :int]))))

  (testing "required keys"
    (is (= #{:name} (collect-required-keys* [:map [:name :string]])))
    (is (= #{:name :age} (collect-required-keys* [:map [:name :string] [:age :int]]))))

  (testing "mixed required/optional keys"
    (is (= #{:name} (collect-required-keys* [:map [:name :string] [:age {:optional true} :int]]))))

  (testing "nested maps"
    (is (= #{:user :name} (collect-required-keys* [:map [:user [:map [:name :string]]]])))))

(deftest collect-optional-keys*-test
  (testing "no optional keys"
    (is (= #{} (collect-optional-keys* :string)))
    (is (= #{} (collect-optional-keys* [:map [:name :string]]))))

  (testing "optional keys"
    (is (= #{:age} (collect-optional-keys* [:map [:age {:optional true} :int]])))
    (is (= #{:age :email} (collect-optional-keys* [:map [:name :string] [:age {:optional true} :int] [:email {:optional true} :string]])))))

(deftest collect-types*-test
  (testing "leaf types"
    (is (= #{:string} (collect-types* :string)))
    (is (= #{:int} (collect-types* :int))))

  (testing "vector schemas"
    (is (= #{:vector :int} (collect-types* [:vector :int])))
    (is (= #{:map :name :string} (collect-types* [:map [:name :string]]))))

  (testing "ignores functions"
    (is (= #{:fn} (collect-types* [:fn string?]))))

  (testing "ignores metadata maps"
    (is (= #{} (collect-types* {:optional true})))))

(deftest collect-leaf-types*-test
  (testing "leaf types only"
    (is (= #{:string} (collect-leaf-types* :string)))
    (is (= #{:int} (collect-leaf-types* :int))))

  (testing "excludes structural keywords"
    (is (= #{} (collect-leaf-types* :map))))

  (testing "vector schemas"
    (is (= #{:int} (collect-leaf-types* [:vector :int])))
    (is (= #{:string} (collect-leaf-types* [:map [:name :string]]))))

  (testing "ignores metadata"
    (is (= #{} (collect-leaf-types* {:optional true})))))

(deftest collect-type-counts*-test
  (testing "leaf types"
    (is (= {:string 1} (collect-type-counts* :string)))
    (is (= {:int 1} (collect-type-counts* :int))))

  (testing "excludes :map"
    (is (= {} (collect-type-counts* :map))))

  (testing "vector schemas"
    (is (= {:int 1} (collect-type-counts* [:vector :int]))))

  (testing "ignores metadata"
    (is (= {} (collect-type-counts* {:optional true})))))

(deftest schema-has-fn?-test
  (testing "no functions"
    (is (not (schema-has-fn? :string)))
    (is (not (schema-has-fn? [:map [:name :string]]))))

  (testing "direct functions"
    (is (schema-has-fn? string?))
    (is (schema-has-fn? pos-int?)))

  (testing "functions in vectors"
    (is (schema-has-fn? [:fn string?]))
    (is (schema-has-fn? [:and :string string?])))

  (testing "functions in maps"
    (is (schema-has-fn? {:validator string?}))))

(deftest collect-custom-fns*-test
  (testing "no functions"
    (is (= #{} (collect-custom-fns* :string)))
    (is (= #{} (collect-custom-fns* [:map [:name :string]]))))

  (testing "ignore bare functions"
    (is (= #{} (collect-custom-fns* string?))))

  (testing "collect functions in :fn context"
    (let [custom-fn (fn [x] (> x 0))
          result (collect-custom-fns* [:fn custom-fn])]
      (is (= 1 (count result)))
      (is (fn? (first result)))))

  (testing "collect functions in :and/:or context"
    (let [custom-fn (fn [x] (> x 0))
          result (collect-custom-fns* [:and :int custom-fn])]
      (is (= 1 (count result)))
      (is (fn? (first result)))))

  (testing "recursive collection"
    (let [custom-fn1 (fn [x] (> x 0))
          custom-fn2 (fn [x] (< x 100))
          result (collect-custom-fns* [:map [:value [:and :int custom-fn1 custom-fn2]]])]
      (is (= 2 (count result))))))

(deftest schema-info-test
  (testing "basic schema info structure"
    (let [info (schema-info :string)]
      (is (contains? info :schema))
      (is (contains? info :structure))
      (is (contains? info :keys))
      (is (contains? info :types))
      (is (contains? info :behavior))

      (is (contains? (:schema info) :valid?))
      (is (contains? (:schema info) :closed?))

      (is (contains? (:structure info) :node-count))
      (is (contains? (:structure info) :max-depth))
      (is (contains? (:structure info) :nested-maps-count))

      (is (contains? (:keys info) :required))
      (is (contains? (:keys info) :optional))

      (is (contains? (:types info) :all))
      (is (contains? (:types info) :leaf))
      (is (contains? (:types info) :counts))

      (is (contains? (:behavior info) :has-fn?))
      (is (contains? (:behavior info) :custom-fns))))

  (testing "simple schema info values"
    (let [info (schema-info :string)]
      (is (true? (get-in info [:schema :valid?])))
      (is (false? (get-in info [:schema :closed?])))
      (is (= 1 (get-in info [:structure :node-count])))
      (is (= 1 (get-in info [:structure :max-depth])))
      (is (= 0 (get-in info [:structure :nested-maps-count])))
      (is (false? (get-in info [:behavior :has-fn?])))
      (is (= #{} (get-in info [:behavior :custom-fns]))))))
