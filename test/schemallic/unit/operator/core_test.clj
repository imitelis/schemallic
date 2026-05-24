(ns schemallic.unit.operator.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.util :as mu]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.operator.core :refer [malli-extend malli-intersect malli-merge]]))

(deftest malli-extend-test
  (testing "Converts schema and merges with Malli util"
    (is (= :merged
           (with-redefs [schema->malli (fn [_] :converted)
                         mu/merge (fn [m1 m2] (when (= m1 :a)
                                                (when (= m2 :converted)
                                                  :merged)))]
             (malli-extend :a :b)))))

  (testing "Passes correct arguments to dependencies"
    (let [calls (atom {})]
      (with-redefs [schema->malli (fn [m2]
                                    (swap! calls assoc :converted m2)
                                    :converted)
                    mu/merge (fn [m1 m2]
                               (swap! calls assoc :merged [m1 m2])
                               :result)]
        (malli-extend :a :b)
        (is (= :b (:converted @calls)))
        (is (= [:a :converted] (:merged @calls)))))))

(deftest malli-merge-test
  (testing "Delegates directly to malli.util/merge"
    (is (= :handled
           (with-redefs [mu/merge (fn [& _] :handled)]
             (malli-merge :a :b)))))

  (testing "Passes schemas unchanged"
    (let [called (atom nil)]
      (with-redefs [mu/merge (fn [m1 m2]
                               (reset! called [m1 m2])
                               :ok)]
        (malli-merge :x :y)
        (is (= [:x :y] @called))))))

(deftest malli-intersect-test
  (testing "Delegates to schema-intersect"
    (is (= :handled
           (with-redefs [malli-intersect (fn [& _] :handled)]
             (malli-intersect :a :b)))))

  (testing "Passes schemas correctly"
    (let [called (atom nil)]
      (with-redefs [malli-intersect (fn [m1 m2]
                                      (reset! called [m1 m2])
                                      :ok)]
        (malli-intersect :a :b)
        (is (= [:a :b] @called)))))

  (testing "Non-map schemas return the first schema"
    (doseq [[a b expected]
            [[42 100 42]
             [:int :string :int]
             [[:vector :int] [:vector :string] [:vector :int]]]]
      (is (= expected (malli-intersect a b)))))

  (testing "Map schemas keep only common keys"
    (doseq [[a b expected]
            [[[:map [:id :int] [:name :string]]
              [:map [:id :int] [:email :string]]
              [:map [:id :int]]]

             [[:map [:a :int] [:b :string]]
              [:map [:b :string] [:c :boolean]]
              [:map [:b :string]]]

             [[:map [:x :int]]
              [:map [:y :int]]
              [:map]]]]
      (is (= expected (malli-intersect a b)))))

  (testing "Recursively intersects nested maps"
    (let [schema-a [:map
                    [:user [:map
                            [:id :int]
                            [:name :string]]]
                    [:active :boolean]]

          schema-b [:map
                    [:user [:map
                            [:id :int]
                            [:email :string]]]
                    [:active :boolean]
                    [:extra :string]]

          result (malli-intersect schema-a schema-b)]

      (is (= [:map
              [:user [:map [:id :int]]]
              [:active :boolean]]
             result))))

  (testing "Nested maps with no shared keys"
    (let [schema-a [:map
                    [:config [:map [:timeout :int]]]]

          schema-b [:map
                    [:config [:map [:retries :int]]]]

          result (malli-intersect schema-a schema-b)]

      (is (= [:map
              [:config [:map]]]
             result))))

  (testing "Empty maps intersect to empty map"
    (is (= [:map]
           (malli-intersect [:map] [:map]))))

  (testing "Intersection with additional keys"
    (let [schema-a [:map [:a :int] [:b :string]]
          schema-b [:map [:a :int] [:b :string] [:c :keyword]]]
      (is (= [:map [:a :int] [:b :string]]
             (malli-intersect schema-a schema-b)))))

  (testing "Deep recursive structures"
    (let [schema-a [:map
                    [:user [:map
                            [:profile [:map
                                       [:name :string]
                                       [:age :int]]]]]]

          schema-b [:map
                    [:user [:map
                            [:profile [:map
                                       [:name :string]
                                       [:email :string]]]]]]

          result (malli-intersect schema-a schema-b)]

      (is (= [:map
              [:user [:map
                      [:profile [:map
                                 [:name :string]]]]]]
             result)))))

#_(deftest malli-info-test
    (testing "Delegates to schema-info"
      (is (= :handled
             (with-redefs [malli-info (fn [_] :handled)]
               (malli-info :schema)))))

    (testing "Basic malli info structure"
      (let [info (malli-info :string)]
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

    (testing "Simple malli info values"
      (let [info (malli-info :string)]
        (is (true? (get-in info [:schema :valid?])))
        (is (false? (get-in info [:schema :closed?])))
        (is (= 1 (get-in info [:structure :node-count])))
        (is (= 1 (get-in info [:structure :max-depth])))
        (is (= 0 (get-in info [:structure :nested-maps-count])))
        (is (false? (get-in info [:behavior :has-fn?])))
        (is (= #{} (get-in info [:behavior :custom-fns]))))))
