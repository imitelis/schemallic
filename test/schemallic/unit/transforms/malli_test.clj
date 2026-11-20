(ns schemallic.unit.transforms.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.core :as s]
   [schemallic.transforms.malli :refer [base->kind branches->malli coll->kind
                                        entries->map entry->malli form->primitive
                                        literal->malli primitives->malli sym->key
                                        type->name var->key]])
  (:import [java.io File]))

(deftest branches->malli-test
  (testing "branches->malli behavior"
    (is (= (branches->malli []) [:any]))
    (is (= (branches->malli [:int]) :int))
    (is (= (branches->malli [:int :string :boolean])
           [:or :int :string :boolean]))))

(deftest entries->map-test
  (testing "converts [[k v] ...] pairs to a map"
    (is (= {:a 1, :b 2} (entries->map [[:a 1] [:b 2]]))))

  (testing "preserves all keys including falsy values"
    (is (= {:x nil, :y false} (entries->map [[:x nil] [:y false]]))))

  (testing "empty input returns empty map"
    (is (= {} (entries->map []))))

  (testing "last value wins for duplicate keys"
    (is (= {:a 2} (entries->map [[:a 1] [:a 2]]))))

  (testing "handles 3-element entries (optional-key style) — extracts first and last"
    (is (= {:age :int} (entries->map [[:age {:optional true} :int]]))))

  (testing "works with keyword? keys and any value type"
    (is (= {:count 42, :name "hello"} (entries->map [[:count 42] [:name "hello"]])))))

(deftest form->primitive-unwrapping-test
  (testing "unwraps single-element primitive vectors"
    (is (= :int (form->primitive [:int])))
    (is (= :number (form->primitive [:number])))
    (is (= :string (form->primitive [:string])))
    (is (= :any (form->primitive [:any]))))

  (testing "leaves non-primitive forms unchanged"
    (is (= [:maybe :number] (form->primitive [:maybe :number])))
    (is (= [:map [:id :int]] (form->primitive [:map [:id :int]])))
    (is (= :int (form->primitive :int)))
    (is (= [:int :string] (form->primitive [:int :string])))
    (is (= [] (form->primitive [])))))

(deftest base->kind-classification-test
  (testing "bare numeric keywords"
    (is (= :numeric (base->kind :int)))
    (is (= :numeric (base->kind :double)))
    (is (= :numeric (base->kind :long))))

  (testing "vector numeric forms"
    (is (= :numeric (base->kind [:int])))
    (is (= :numeric (base->kind [:int {:min 1}]))))

  (testing "string"
    (is (= :string (base->kind :string)))
    (is (= :string (base->kind [:string])))
    (is (= :string (base->kind [:string {:min 1}]))))

  (testing "bare collection keywords"
    (is (= :collection (base->kind :vector)))
    (is (= :collection (base->kind :set)))
    (is (= :collection (base->kind :list))))

  (testing "vector collection forms"
    (is (= :collection (base->kind [:vector :int])))
    (is (= :collection (base->kind [:set :string]))))

  (testing "other types"
    (is (= :other (base->kind :boolean)))
    (is (= :other (base->kind :keyword)))
    (is (= :collection (base->kind :map)))
    (is (= :collection (base->kind :map-of)))
    (is (= :collection (base->kind :tuple)))
    (is (= :other (base->kind nil)))
    (is (= :other (base->kind 42)))))

(deftest coll->kind-classification-test
  (testing "classifies vector-like bases as :vec"
    (is (= :vec (coll->kind :vector)))
    (is (= :vec (coll->kind [:vector :int])))
    (is (= :vec (coll->kind :list)))
    (is (= :vec (coll->kind [:list :string])))
    (is (= :vec (coll->kind :sequential))))

  (testing "classifies sets as :set"
    (is (= :set (coll->kind :set)))
    (is (= :set (coll->kind [:set :int]))))

  (testing "classifies maps as :map"
    (is (= :map (coll->kind :map)))
    (is (= :map (coll->kind [:map [:a :int]])))
    (is (= :map (coll->kind :map-of)))
    (is (= :map (coll->kind [:map-of :keyword :int]))))

  (testing "classifies tuples as :tuple"
    (is (= :tuple (coll->kind :tuple)))
    (is (= :tuple (coll->kind [:tuple :int :string]))))

  (testing "returns nil for non-collection bases"
    (is (nil? (coll->kind :int)))
    (is (nil? (coll->kind [:int])))
    (is (nil? (coll->kind :string)))
    (is (nil? (coll->kind nil)))))

(deftest type->name-descriptions-test
  (testing "returns human-readable descriptions for basic types"
    (doseq [[t expected] [[:string "a string"]
                          [:int "an integer"]
                          [:number "a number"]
                          [:float "a float"]
                          [:double "a double"]
                          [:boolean "a boolean"]
                          [:keyword "a keyword"]
                          [:symbol "a symbol"]
                          [:uuid "a UUID"]
                          [:inst "an instant"]]]
      (is (= expected (type->name t)))))

  (testing "returns nil for non-basic keywords"
    (is (nil? (type->name :custom)))
    (is (nil? (type->name :vector)))
    (is (nil? (type->name nil)))))

(deftest var->key-test
  (testing "derives a namespace-qualified keyword from a var"
    (let [v (intern (create-ns 'schemallic.test.var-key) 'Tree 42)]
      (is (= :schemallic.test.var-key/Tree (var->key v)))))

  (testing "includes the var's schema name"
    (let [v (intern (create-ns 'schemallic.test.other) 'User {:name :string})]
      (is (= :schemallic.test.other/User (var->key v))))))

(deftest sym->key-test
  (testing "qualifies unqualified symbols with the current namespace"
    (binding [*ns* (create-ns 'foo.ns)]
      (is (= 'foo.ns/User (sym->key 'User)))))

  (testing "leaves already-qualified symbols unchanged"
    (is (= 'other.ns/User (sym->key 'other.ns/User))))

  (testing "leaves non-symbols unchanged"
    (is (= :user (sym->key :user)))
    (is (nil? (sym->key nil))))

  (testing "returns the bare symbol when *ns* is unavailable"
    (binding [*ns* nil]
      (is (= 'User (sym->key 'User))))))

(deftest literal->malli-scalars-and-collections-test
  (testing "scalar literals"
    (doseq [v [42 3.14 "hello" true false :foo 'bar]]
      (is (= (literal->malli v) [:= v]))))

  (testing "literal collections/maps"
    (doseq [v [[1 2 3] '(1 2 3) #{:x :y} ["a" "b"] {:name "john"}]]
      (is (m/validate (literal->malli v) v)))))

(deftest literal->malli-unsupported-and-sets-test
  (testing "unsupported types throw"
    (doseq [v [(File. "test") [1 (atom 2)] {:a (fn [] 1)} (atom 42) (fn [x] (* x 2))]]
      (is (thrown? Exception (literal->malli v)))))

  (testing "literal sets"
    (is (= (literal->malli #{:admin :user}) [:= #{:admin :user}]))
    (is (thrown? Exception (literal->malli #{s/Str :literal})))))

(deftest entry->malli-test
  (let [;; f that wraps maps in [:map ...] and sets in [:set ...], propagating metadata
        ->malliform (fn ->malliform [v]
                      (cond (map? v)
                            (let [m (meta v)
                                  entries (mapv (fn [[k v2]] [k (->malliform v2)]) v)]
                              (if (seq m)
                                (into [:map m] entries)
                                (into [:map] entries)))
                            (set? v)
                            (let [m (meta v)
                                  elems (mapv ->malliform (seq v))]
                              (if (seq m)
                                (into [:set m] elems)
                                (into [:set] elems)))
                            :else v))]
    (testing "basic entry without metadata"
      (is (= (entry->malli [:x 'int] ->malliform)
             [:x 'int])))

    (testing "entry with ^{} metadata on value"
      (let [v (with-meta 'int {:required true})]
        (is (= (entry->malli [:x v] ->malliform)
               [:x {:required true} 'int]))))

    (testing "entry-meta fallback for non-IObj value"
      (is (= (entry->malli [:x 'int] ->malliform {:x {:required true}})
             [:x {:required true} 'int])))

    (testing "^{} on value takes precedence over entry-meta"
      (let [v (with-meta 'int {:from-value true})]
        (is (= (entry->malli [:x v] ->malliform {:x {:from-entry true}})
               [:x {:from-value true} 'int]))))

    (testing "nested map value keeps its own metadata"
      (let [v (with-meta {:bio 'string} {:closed true})]
        (is (= (entry->malli [:profile v] ->malliform)
               [:profile [:map {:closed true} [:bio 'string]]]))))

    (testing "nested set value keeps its own metadata"
      (let [v (with-meta #{'keyword} {:description "tags"})]
        (is (= (entry->malli [:tags v] ->malliform)
               [:tags [:set {:description "tags"} 'keyword]]))))

    (testing "optional key becomes [:key {:optional true} type]"
      (is (= (entry->malli [(s/optional-key :email) 'string] ->malliform)
             [:email {:optional true} 'string])))

    (testing "optional key with ^{} metadata"
      (let [v (with-meta 'string {:description "Primary email"})]
        (is (= (entry->malli [(s/optional-key :email) v] ->malliform)
               [:email {:optional true :description "Primary email"} 'string]))))

    (testing "optional key with entry-meta fallback"
      (is (= (entry->malli [(s/optional-key :email) 'string] ->malliform
                           {(s/optional-key :email) {:required true}})
             [:email {:optional true :required true} 'string])))

    (testing "nested map under optional key keeps its metadata"
      (let [v (with-meta {:name 'string} {:closed true})]
        (is (= (entry->malli [(s/optional-key :profile) v] ->malliform)
               [:profile {:optional true} [:map {:closed true} [:name 'string]]]))))))

(deftest entry->malli-plain-keyword-value-test
  (is (= [:age 'int] (entry->malli [:age 'int] identity))))

(deftest entry->malli-entry-meta-on-plain-value-test
  (is (= [:x {:doc "age"} 'int]
         (entry->malli [:x 'int] identity {:x {:doc "age"}}))))

(deftest entry->malli-string-key-test
  (is (= ["name" 'string] (entry->malli ["name" 'string] identity))))

(deftest primitives->malli-unwrapping-test
  (testing "unwrapping single-element primitives"
    (doseq [[input expected] [[[:string] [:string]]
                              [[:int] [:int]]
                              [[:boolean] [:boolean]]
                              [[:map [:name [:string]]] [:map [:name :string]]]
                              [[:vector [:string]] [:vector :string]]
                              [[:tuple [:int] [:boolean]] [:tuple :int :boolean]]
                              [[:maybe [:string]] [:maybe :string]]
                              [[:or [:string] [:int]] [:or :string :int]]
                              [[:and [:string] [:int]] [:and :string :int]]]]
      (is (= (primitives->malli input) expected)))))

(deftest primitives->malli-map-properties-test
  (testing "map properties with multiple keys are preserved"
    (let [input [:map {:closed true :description "record"} [:a [:string]]]]
      (is (= (primitives->malli input)
             [:map {:closed true :description "record"} [:a :string]])))))

(deftest primitives->malli-nested-structures-test
  (testing "nested structures"
    (let [input [:map
                 [:user [:map [:id [:int]] [:name [:string]]]]
                 [:roles [:vector [:string]]]
                 [:active [:maybe [:boolean]]]]
          expected [:map
                    [:user [:map [:id :int] [:name :string]]]
                    [:roles [:vector :string]]
                    [:active [:maybe :boolean]]]]
      (is (= (primitives->malli input) expected)))))

(deftest primitives->malli-optional-keys-test
  (testing "optional keys and metadata"
    (let [input [:map
                 [:name {:optional true} [:string]]
                 [:settings {:optional true} [:vector [:string]]]]
          expected [:map
                    [:name {:optional true} :string]
                    [:settings {:optional true} [:vector :string]]]]
      (is (= (primitives->malli input) expected)))))

(deftest primitives->malli-empty-collections-test
  (testing "empty collections remain"
    (doseq [v [[:map] [:vector] [:or]]]
      (is (= (primitives->malli v) v)))))

(deftest primitives->malli-complex-nested-test
  (testing "complex nested example"
    (let [input [:map
                 [:id [:int]]
                 [:profile [:map [:name [:string]] [:avatar {:optional true} [:string]]]]
                 [:settings {:optional true} [:map
                                              [:theme [:string]]
                                              [:notifications {:optional true} [:boolean]]
                                              [:privacy {:optional true} [:map-of :keyword [:boolean]]]]]
                 [:social {:optional true} [:vector [:maybe [:string]]]]]
          expected [:map
                    [:id :int]
                    [:profile [:map [:name :string] [:avatar {:optional true} :string]]]
                    [:settings {:optional true}
                     [:map
                      [:theme :string]
                      [:notifications {:optional true} :boolean]
                      [:privacy {:optional true} [:map-of :keyword :boolean]]]]
                    [:social {:optional true} [:vector [:maybe :string]]]]]
      (is (= (primitives->malli input) expected)))))

(deftest primitives->malli-map-of-primitives-test
  (is (= [:map-of :keyword :int]
         (primitives->malli [:map-of :keyword [:int]]))))

(deftest form->primitive-nested-wrappers-test
  (testing "nested wrappers stay unchanged"
    (is (= [:maybe [:int]] (form->primitive [:maybe [:int]])))
    (is (= [:vector [:string]] (form->primitive [:vector [:string]])))
    (is (= :int (form->primitive [:int])))))

(deftest base->kind-temporal-primitives-test
  (testing "uuid and inst bases are other kinds"
    (is (= :other (base->kind :uuid)))
    (is (= :other (base->kind :inst)))
    (is (= :other (base->kind [:uuid])))))

(deftest coll->kind-empty-collections-test
  (testing "empty collection vectors classify by head"
    (is (= :vec (coll->kind [:vector])))
    (is (= :set (coll->kind [:set])))
    (is (= :map (coll->kind [:map])))))

(deftest type->name-unknown-forms-test
  (testing "non-basic type keywords have no description"
    (is (nil? (type->name :custom)))
    (is (nil? (type->name :any)))
    (is (= "a UUID" (type->name :uuid)))))

(deftest literal->malli-empty-literals-test
  (testing "empty collections remain literal schemas"
    (is (= (literal->malli []) [:= []]))
    (is (= :fn (first (literal->malli {}))))
    (is (= (literal->malli #{}) [:= #{}]))))

(deftest primitives->malli-deep-map-of-test
  (testing "nested values inside map-of are simplified"
    (is (= [:map-of :keyword :string]
           (primitives->malli [:map-of :keyword [:string]])))))
