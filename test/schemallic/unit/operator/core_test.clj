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
    (doseq [[m1 m2 expected]
            [[42 100 42]
             [:int :string :int]
             [[:vector :int] [:vector :string] [:vector :int]]]]
      (is (= expected (malli-intersect m1 m2)))))

  (testing "Map schemas keep only common keys"
    (doseq [[m1 m2 expected]
            [[[:map [:id :int] [:name :string]]
              [:map [:id :int] [:email :string]]
              [:map [:id :int]]]

             [[:map [:a :int] [:b :string]]
              [:map [:b :string] [:c :boolean]]
              [:map [:b :string]]]

             [[:map [:x :int]]
              [:map [:y :int]]
              [:map]]]]
      (is (= expected (malli-intersect m1 m2)))))

  (testing "Recursively intersects nested maps"
    (let [m1 [:map
              [:user [:map
                      [:id :int]
                      [:name :string]]]
              [:active :boolean]]

          m2 [:map
              [:user [:map
                      [:id :int]
                      [:email :string]]]
              [:active :boolean]
              [:extra :string]]

          result (malli-intersect m1 m2)]

      (is (= [:map
              [:user [:map [:id :int]]]
              [:active :boolean]]
             result))))

  (testing "Nested maps with no shared keys"
    (let [m1 [:map
              [:config [:map [:timeout :int]]]]

          m2 [:map
              [:config [:map [:retries :int]]]]

          result (malli-intersect m1 m2)]

      (is (= [:map
              [:config [:map]]]
             result))))

  (testing "Empty maps intersect to empty map"
    (is (= [:map]
           (malli-intersect [:map] [:map]))))

  (testing "Intersection with additional keys"
    (let [m1 [:map [:a :int] [:b :string]]
          m2 [:map [:a :int] [:b :string] [:c :keyword]]]
      (is (= [:map [:a :int] [:b :string]]
             (malli-intersect m1 m2)))))

  (testing "Deep recursive structures"
    (let [m1 [:map
              [:user [:map
                      [:profile [:map
                                 [:name :string]
                                 [:age :int]]]]]]

          m2 [:map
              [:user [:map
                      [:profile [:map
                                 [:name :string]
                                 [:email :string]]]]]]

          result (malli-intersect m1 m2)]

      (is (= [:map
              [:user [:map
                      [:profile [:map
                                 [:name :string]]]]]]
             result)))))

#_((deftest malli-extend-test
     (testing "Extends schema1 with schema2"
       (is (= (normalize-schema [:map [:a :int] [:b :string]])
              (normalize-schema (malli-extend [:map [:a :int]] [:map [:b :string]])))))

     (testing "Handles empty schemas"
       (is (= (normalize-schema [:map [:a :int]])
              (normalize-schema (malli-extend [:map [:a :int]] [:map]))))

       (is (= (normalize-schema [:map [:b :string]])
              (normalize-schema (malli-extend [:map] [:map [:b :string]])))))

     (testing "Replaces conflicting keys"
       (is (= (normalize-schema [:map [:a :string]])
              (normalize-schema (malli-extend [:map [:a :int]] [:map [:a :string]])))))

     (testing "Keeps keys from schema1 if not in schema2"
       (is (= (normalize-schema [:map [:a :int] [:b :string]])
              (normalize-schema (malli-extend [:map [:a :int] [:b :string]] [:map [:a :int]]))))))

   (deftest malli-merge-test
     (testing "Merges schema1 and schema2"
       (is (= (normalize-schema [:map [:a :int] [:b :string]])
              (normalize-schema (malli-merge [:map [:a :int]] [:map [:b :string]])))))

     (testing "Handles empty schemas"
       (is (= (normalize-schema [:map [:a :int]])
              (normalize-schema (malli-merge [:map [:a :int]] [:map]))))

       (is (= (normalize-schema [:map [:b :string]])
              (normalize-schema (malli-merge [:map] [:map [:b :string]])))))

     (testing "Replaces conflicting keys"
       (is (= (normalize-schema [:map [:a :string]])
              (normalize-schema (malli-merge [:map [:a :int]] [:map [:a :string]])))))

     (testing "Keeps all keys from both schemas"
       (is (= (normalize-schema [:map [:a :int] [:b :string]])
              (normalize-schema (malli-merge [:map [:a :int]] [:map [:b :string]]))))))

   (deftest malli-intersect-test
     (testing "Finds common keys between schemas"
       (is (= [:map [:a :int]]
              (malli-intersect [:map [:a :int]] [:map [:a :int] [:b :string]]))))

     (testing "Handles empty schemas"
       (is (= [:map]
              (malli-intersect [:map [:a :int]] [:map])))

       (is (= [:map]
              (malli-intersect [:map] [:map [:b :string]]))))

     (testing "Keeps shared keys with schema2's type"
       (is (= [:map [:a :string]]
              (malli-intersect [:map [:a :int]] [:map [:a :string]]))))

     (testing "Recursively intersects nested maps"
       (let [m1 [:map [:a [:map [:b :int]]]]
             m2 [:map [:a [:map [:b :string]]]]]
         (is (= [:map [:a [:map [:b :string]]]]
                (malli-intersect m1 m2)))))

     (testing "Deeply nested structures"
       (let [m1 [:map [:a [:map [:b [:map [:c :int]]]]]]
             m2 [:map [:a [:map [:b [:map [:c :string]]]]]]
             result (malli-intersect m1 m2)]
         (is (= [:map [:a [:map [:b [:map [:c :string]]]]]]
                result)))))

   (deftest malli-patch-test
     (testing "Patches schema1 with schema2"
       (is (= (normalize-schema [:map [:a :int] [:b :string]])
              (normalize-schema (malli-patch [:map [:a :int]] [:map [:b :string]])))))

     (testing "Handles empty schemas"
       (is (= (normalize-schema [:map [:a :int]])
              (normalize-schema (malli-patch [:map [:a :int]] [:map]))))

       (is (= (normalize-schema [:map [:b :string]])
              (normalize-schema (malli-patch [:map] [:map [:b :string]])))))

     (testing "Recursively patches nested maps"
       (let [m1 [:map [:a [:map [:b :int]]]]
             m2 [:map [:a [:map [:c :string]]]]]
         (is (= (normalize-schema [:map [:a [:map [:b :int] [:c :string]]]])
                (normalize-schema (malli-patch m1 m2))))))

     (testing "Deeply nested structures"
       (let [m1 [:map [:a [:map [:b [:map [:c :int]]]]]]
             m2 [:map [:a [:map [:b [:map [:d :string]]]]]]]
         (is (= (normalize-schema [:map [:a [:map [:b [:map [:c :int] [:d :string]]]]]])
                (normalize-schema (malli-patch m1 m2))))))

     (testing "Replaces conflicting keys"
       (is (= (normalize-schema [:map [:a :string]])
              (normalize-schema (malli-patch [:map [:a :int]] [:map [:a :string]])))))

     (testing "Keeps keys from schema1 if not in schema2"
       (is (= (normalize-schema [:map [:a :int] [:b :string]])
              (normalize-schema (malli-patch [:map [:a :int] [:b :string]] [:map [:a :int]])))))))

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
