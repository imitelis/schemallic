(ns schemallic.unit.operator.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.operator.core :refer [malli-extend
                                     malli-info
                                     malli-intersect
                                     malli-merge
                                     malli-patch]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest malli-extend-test
  (testing "adds new keys from m2 into m1"
    (is (= [:map [:a :int] [:b :string]]
           (m/form (malli-extend [:map [:a :int]] [:map [:b :string]])))))

  (testing "first schema wins on conflict — existing keys never overwritten"
    (is (= [:map [:a :int]]
           (m/form (malli-extend [:map [:a :int]] [:map [:a :string]])))))

  (testing "preserves all keys from both schemas"
    (let [result (m/form (malli-extend [:map [:a :int] [:b :boolean]] [:map [:c :string]]))]
      (is (some #(= % [:a :int]) (rest result)))
      (is (some #(= % [:b :boolean]) (rest result)))
      (is (some #(= % [:c :string]) (rest result)))))

  (testing "non-map m1 is returned unchanged"
    (is (= :int (malli-extend :int [:map [:a :string]])))
    (is (= [:= 1] (malli-extend [:= 1] [:map [:a :string]]))))

  (testing "non-map m2 is ignored (m1 returned)"
    (is (= [:map [:a :int]] (m/form (malli-extend [:map [:a :int]] :string)))))

  (testing "preserves optional flag on existing keys"
    (let [m1   [:map {:closed true} [:a :int] [:b {:optional true} :string]]
          m2   [:map {:closed true} [:c :boolean]]
          result (m/form (malli-extend m1 m2))]
      (is (some #(= % [:b {:optional true} :string]) (rest result)))))

  (testing "new optional key from m2 is preserved"
    (let [m1   [:map {:closed true} [:a :int]]
          m2   [:map {:closed true} [:b {:optional true} :string]]
          result (m/form (malli-extend m1 m2))]
      (is (some #(= % [:b {:optional true} :string]) (rest result)))))

  (testing "nested optional keys preserved through recursive extend"
    (let [m1   [:map [:user [:map [:id :int]]]]
          m2   [:map [:user [:map [:email {:optional true} :string]]]]
          result (m/form (malli-extend m1 m2))
          user-entry (first (filter #(= (first %) :user) (rest result)))
          user-map (second user-entry)]
      (is (some #(= % [:email {:optional true} :string]) (rest user-map))))))

(deftest malli-merge-test
  (testing "merges two flat maps"
    (is (= [:map [:a :int] [:b :string]]
           (m/form (malli-merge [:map [:a :int]] [:map [:b :string]])))))

  (testing "second schema overrides first on conflict"
    (is (= [:map [:a :string]]
           (m/form (malli-merge [:map [:a :int]] [:map [:a :string]])))))

  (testing "extend is additive, merge overrides — they differ on conflict"
    (let [m1 [:map [:a :int] [:b :boolean]]
          m2 [:map [:c :string] [:a :keyword]]]
      (is (not= (m/form (malli-merge m1 m2))
                (m/form (malli-extend m1 m2))))))

  (testing "m2 optional overrides m1 required"
    (let [m1   [:map {:closed true} [:a :int]]
          m2   [:map {:closed true} [:a {:optional true} :string]]
          result (m/form (malli-merge m1 m2))]
      (is (some #(= % [:a {:optional true} :string]) (rest result)))))

  (testing "m2 required overrides m1 optional"
    (let [m1   [:map {:closed true} [:a {:optional true} :int]]
          m2   [:map {:closed true} [:a :string]]
          result (m/form (malli-merge m1 m2))]
      (is (some #(= % [:a :string]) (rest result)))))

  (testing "m2 optional key added alongside m1 optional key"
    (let [m1   [:map {:closed true} [:a {:optional true} :int]]
          m2   [:map {:closed true} [:b {:optional true} :string]]
          result (m/form (malli-merge m1 m2))]
      (is (some #(= % [:a {:optional true} :int]) (rest result)))
      (is (some #(= % [:b {:optional true} :string]) (rest result))))))

(deftest malli-intersect-test
  (testing "returns only shared keys"
    (let [result (m/form (malli-intersect [:map [:a :int] [:b :string]]
                                          [:map [:a :int] [:c :boolean]]))]
      (is (some #(= % [:a :int]) (rest result)))
      (is (not (some #(= (first %) :b) (rest result))))
      (is (not (some #(= (first %) :c) (rest result))))))

  (testing "returns empty map when no shared keys"
    (let [result (m/form (malli-intersect [:map [:a :int]]
                                          [:map [:b :string]]))]
      (is (= :map result))))

  (testing "recurses into nested maps"
    (let [result (m/form (malli-intersect [:map [:nested [:map [:x :int] [:y :string]]]]
                                          [:map [:nested [:map [:x :int] [:z :boolean]]]]))
          nested (second (first (filter #(= (first %) :nested) (rest result))))]
      (is (some #(= % [:x :int]) (rest nested)))
      (is (not (some #(= (first %) :y) (rest nested))))
      (is (not (some #(= (first %) :z) (rest nested))))))

  (testing "non-map m1 is returned unchanged"
    (is (= :int (malli-intersect :int [:map [:a :string]])))
    (is (= [:= 1] (malli-intersect [:= 1] [:map [:a :string]]))))

  (testing "non-map m2 is ignored (m1 returned)"
    (is (= [:map [:a :int]] (m/form (malli-intersect [:map [:a :int]] :string)))))

  (testing "both optional — result is optional"
    (let [m1   [:map {:closed true} [:a :int] [:b {:optional true} :int]]
          m2   [:map {:closed true} [:a :int] [:b {:optional true} :int]]
          result (m/form (malli-intersect m1 m2))]
      (is (some #(= % [:b {:optional true} :int]) (rest result)))))

  (testing "m1 optional, m2 required — required wins"
    (let [m1   [:map {:closed true} [:a :int] [:b {:optional true} :int]]
          m2   [:map {:closed true} [:a :int] [:b :int]]
          result (m/form (malli-intersect m1 m2))]
      (is (some #(= % [:b :int]) (rest result)))
      (is (not (some #(= % [:b {:optional true} :int]) (rest result))))))

  (testing "m1 required, m2 optional — required wins"
    (let [m1   [:map {:closed true} [:a :int] [:b :int]]
          m2   [:map {:closed true} [:a :int] [:b {:optional true} :int]]
          result (m/form (malli-intersect m1 m2))]
      (is (some #(= % [:b :int]) (rest result)))
      (is (not (some #(= % [:b {:optional true} :int]) (rest result))))))

  (testing "nested optional — required wins at nested level"
    (let [m1   [:map [:user [:map [:id :int] [:email {:optional true} :int]]]]
          m2   [:map [:user [:map [:id :int] [:email :int]]]]
          result (m/form (malli-intersect m1 m2))
          user-entry (first (filter #(= (first %) :user) (rest result)))
          user-map (second user-entry)]
      (is (some #(= % [:email :int]) (rest user-map)))
      (is (not (some #(= % [:email {:optional true} :int]) (rest user-map)))))))

(deftest malli-intersect-entry-props-test
  (testing "three-element entries without :optional true are required"
    (let [m1   [:map [:a {:description "age"} :int]]
          m2   [:map [:a {:description "age"} :int]]
          result (m/form (malli-intersect m1 m2))
          entry (first (filter #(= (first %) :a) (rest result)))]
      (is (= [:a :int] entry)))))

(deftest malli-patch-test
  (testing "adds new keys from m2 into m1"
    (let [result (m/form (malli-patch [:map [:a :int]] [:map [:b :string]]))]
      (is (some #(= % [:a :int]) (rest result)))
      (is (some #(= % [:b :string]) (rest result)))))

  (testing "m2 values override m1 on conflict"
    (let [result (m/form (malli-patch [:map [:a :int]] [:map [:a :string]]))]
      (is (some #(= % [:a :string]) (rest result)))
      (is (not (some #(= % [:a :int]) (rest result))))))

  (testing "non-map m2 replaces m1 (seed wins)"
    (is (= :string
           (m/form (malli-patch [:map [:a :int]] :string)))))

  (testing "recursive patch on nested maps"
    (let [result (m/form (malli-patch [:map [:nested [:map [:x :int] [:y :string]]]]
                                      [:map [:nested [:map [:x :keyword] [:z :boolean]]]]))
          nested (second (first (filter #(= (first %) :nested) (rest result))))]
      (is (some #(= % [:x :keyword]) (rest nested)))
      (is (some #(= % [:y :string]) (rest nested)))
      (is (some #(= % [:z :boolean]) (rest nested)))))

  (testing "patches :map-of value schema, adopts key schema from m2"
    (let [result (m/form (malli-patch [:map-of :int :string]
                                      [:map-of :keyword :boolean]))]
      (is (= [:map-of :keyword :boolean] result))))

  (testing "m2 optional overrides m1 required — optional stripped by patch"
    (let [m1   [:map {:closed true} [:a :int]]
          m2   [:map {:closed true} [:a {:optional true} :string]]
          result (m/form (malli-patch m1 m2))]
      (is (some #(= % [:a :string]) (rest result)))))

  (testing "m2 required overrides m1 optional — optional stripped by patch"
    (let [m1   [:map {:closed true} [:a {:optional true} :int]]
          m2   [:map {:closed true} [:a :string]]
          result (m/form (malli-patch m1 m2))]
      (is (some #(= % [:a :string]) (rest result)))))

  (testing "m2 unique optional key is added"
    (let [m1   [:map {:closed true} [:a :int]]
          m2   [:map {:closed true} [:b {:optional true} :string]]
          result (m/form (malli-patch m1 m2))]
      (is (some #(= % [:b {:optional true} :string]) (rest result)))))

  (testing "m1 optional key preserved when m2 doesn't touch it"
    (let [m1   [:map {:closed true} [:a {:optional true} :int] [:b :string]]
          m2   [:map {:closed true} [:b :boolean]]
          result (m/form (malli-patch m1 m2))]
      (is (some #(= % [:a {:optional true} :int]) (rest result)))
      (is (some #(= % [:b :boolean]) (rest result))))))

(deftest malli-info-test
  (let [schema [:map [:name :string] [:age :int]]
        info   (malli-info schema)]

    (testing "returns all top-level keys"
      (is (contains? info :schema))
      (is (contains? info :structure))
      (is (contains? info :keys))
      (is (contains? info :types))
      (is (contains? info :behavior)))

    (testing ":schema section"
      (is (contains? (:schema info) :valid?))
      (is (contains? (:schema info) :closed?))
      (is (get-in info [:schema :valid?])))

    (testing ":structure section"
      (is (contains? (:structure info) :total-nodes))
      (is (contains? (:structure info) :max-depth))
      (is (contains? (:structure info) :nested-maps))
      (is (pos? (get-in info [:structure :total-nodes])))
      (is (= 3 (get-in info [:structure :max-depth])))
      (is (= 1 (get-in info [:structure :nested-maps]))))

    (testing ":keys section"
      (is (contains? (:keys info) :required))
      (is (contains? (:keys info) :optional))
      (is (= #{:name :age} (set (get-in info [:keys :required]))))
      (is (empty? (get-in info [:keys :optional]))))

    (testing ":types section"
      (is (contains? (:types info) :all))
      (is (contains? (:types info) :leaf))
      (is (contains? (:types info) :counts))
      (is (= #{:string :int} (set (get-in info [:types :leaf]))))
      (is (pos? (get-in info [:types :counts :int]))))

    (testing ":behavior section"
      (is (contains? (:behavior info) :has-fn?))
      (is (contains? (:behavior info) :custom-fns))
      (is (not (get-in info [:behavior :has-fn?])))
      (is (empty? (get-in info [:behavior :custom-fns])))))

  (testing "with optional keys and fns"
    (let [schema [:map [:x {:optional true} [:fn string?]] [:y :int]]
          info   (malli-info schema)]
      (is (= #{:y} (set (get-in info [:keys :required]))))
      (is (= #{:x} (set (get-in info [:keys :optional]))))
      (is (get-in info [:behavior :has-fn?])))))

(deftest malli-extend-error-test
  (testing "throws on nil m1"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-extend nil [:map [:a :int]]))))
  (testing "throws on nil m2"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-extend [:map [:a :int]] nil)))))

(deftest malli-merge-error-test
  (testing "throws on nil m1"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-merge nil [:map [:a :int]]))))
  (testing "throws on nil m2"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-merge [:map [:a :int]] nil)))))

(deftest malli-intersect-error-test
  (testing "throws on nil m1"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-intersect nil [:map [:a :int]]))))
  (testing "throws on nil m2"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-intersect [:map [:a :int]] nil)))))

(deftest malli-patch-error-test
  (testing "throws on nil m1"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-patch nil [:map [:a :int]]))))
  (testing "throws on nil m2"
    (is (thrown-with-msg? ExceptionInfo #"must not be nil"
                          (malli-patch [:map [:a :int]] nil)))))

(deftest malli-info-error-test
  (testing "processes nil schema gracefully"
    (let [info (malli-info nil)]
      (is (not (get-in info [:schema :valid?]))))))

(deftest malli-extend-edge-cases-test
  (testing "both empty maps — result is empty"
    (is (= :map (m/form (malli-extend [:map] [:map])))))

  (testing "m1 has props, m2 empty — props preserved"
    (is (= [:map {:closed true}] (m/form (malli-extend [:map {:closed true}] [:map])))))

  (testing "m2 has more keys than m1 — all preserved"
    (let [m1 [:map [:a :int]]
          m2 [:map [:b :string] [:c :boolean] [:d :keyword]]
          result (m/form (malli-extend m1 m2))]
      (is (= 4 (count (rest result))))
      (is (some #(= (first %) :a) (rest result)))
      (is (some #(= (first %) :b) (rest result)))
      (is (some #(= (first %) :c) (rest result)))
      (is (some #(= (first %) :d) (rest result)))))

  (testing "deeply nested optional keys preserved"
    (let [m1 [:map [:a [:map [:b [:map [:c :int]]]]]]
          m2 [:map [:a [:map [:b [:map [:d {:optional true} :string]]]]]]
          result (m/form (malli-extend m1 m2))
          a-entry (first (filter #(= (first %) :a) (rest result)))
          b-entry (first (filter #(= (first %) :b) (rest (second a-entry))))
          b-map (second b-entry)]
      (is (some #(= % [:c :int]) (rest b-map)))
      (is (some #(= % [:d {:optional true} :string]) (rest b-map)))))

  (testing "m1 optional keys survive alongside m2 new keys"
    (let [m1 [:map [:a {:optional true} :int] [:b :string]]
          m2 [:map [:c :boolean]]
          result (m/form (malli-extend m1 m2))]
      (is (some #(= % [:a {:optional true} :int]) (rest result)))
      (is (some #(= % [:b :string]) (rest result)))
      (is (some #(= % [:c :boolean]) (rest result))))))

(deftest malli-intersect-edge-cases-test
  (testing "identical maps — full intersection"
    (let [m [:map {:closed true} [:a :int] [:b :string]]
          result (m/form (malli-intersect m m))]
      (is (some #(= % [:a :int]) (rest result)))
      (is (some #(= % [:b :string]) (rest result)))))

  (testing "all keys shared — full intersection"
    (let [m1 [:map [:a :int] [:b :string] [:c :boolean]]
          m2 [:map [:a :int] [:b :string] [:c :boolean]]
          result (m/form (malli-intersect m1 m2))]
      (is (= 3 (count (rest result))))))

  (testing "props from m1 preserved in result"
    (let [m1 [:map {:closed true} [:a :int] [:b :string]]
          m2 [:map {:open true} [:a :int]]
          result (m/form (malli-intersect m1 m2))]
      (is (= {:closed true} (second result)))
      (is (some #(= % [:a :int]) (rest result)))
      (is (not (some #(= (first %) :b) (rest result))))))

  (testing "empty intersection — no shared keys"
    (let [result (m/form (malli-intersect [:map [:a :int]]
                                          [:map [:b :string]]))]
      (is (= :map result))))

  (testing "all optional in both — all optional in result"
    (let [m1 [:map [:a {:optional true} :int] [:b {:optional true} :string]]
          m2 [:map [:a {:optional true} :int] [:b {:optional true} :string]]
          result (m/form (malli-intersect m1 m2))]
      (is (some #(= % [:a {:optional true} :int]) (rest result)))
      (is (some #(= % [:b {:optional true} :string]) (rest result)))))

  (testing "deeply nested — intersection recurses correctly"
    (let [m1 [:map [:x [:map [:a :int] [:b :string] [:c :boolean]]]]
          m2 [:map [:x [:map [:a :int] [:b :int] [:d :keyword]]]]
          result (m/form (malli-intersect m1 m2))
          x-entry (first (filter #(= (first %) :x) (rest result)))
          x-map (second x-entry)]
      (is (= 2 (count (rest x-map))))
      (is (some #(= % [:a :int]) (rest x-map)))
      (is (some #(= % [:b :string]) (rest x-map)))
      (is (not (some #(= (first %) :c) (rest x-map))))
      (is (not (some #(= (first %) :d) (rest x-map)))))))

(deftest malli-patch-edge-cases-test
  (testing "m1 props preserved, m2 adds new keys"
    (let [m1 [:map {:closed true} [:a :int]]
          m2 [:map [:b :string]]
          result (m/form (malli-patch m1 m2))]
      (is (= {:closed true} (second result)))
      (is (some #(= % [:a :int]) (rest result)))
      (is (some #(= % [:b :string]) (rest result)))))

  (testing "m2 overrides all m1 keys"
    (let [m1 [:map [:a :int] [:b :string]]
          m2 [:map [:a :keyword] [:b :boolean]]
          result (m/form (malli-patch m1 m2))]
      (is (some #(= % [:a :keyword]) (rest result)))
      (is (some #(= % [:b :boolean]) (rest result)))
      (is (not (some #(= % [:a :int]) (rest result))))
      (is (not (some #(= % [:b :string]) (rest result))))))

  (testing "m1 optional key preserved when m2 doesn't touch it"
    (let [m1 [:map [:a {:optional true} :int] [:b :string]]
          m2 [:map [:c :boolean]]
          result (m/form (malli-patch m1 m2))]
      (is (some #(= % [:a {:optional true} :int]) (rest result)))
      (is (some #(= % [:b :string]) (rest result)))
      (is (some #(= % [:c :boolean]) (rest result)))))

  (testing "deeply nested patch preserves structure"
    (let [m1 [:map [:a [:map [:b [:map [:c :int] [:d :string]]]]]]
          m2 [:map [:a [:map [:b [:map [:c :keyword] [:e :boolean]]]]]]
          result (m/form (malli-patch m1 m2))
          a-entry (first (filter #(= (first %) :a) (rest result)))
          b-map (second (first (filter #(= (first %) :b) (rest (second a-entry)))))]
      (is (some #(= % [:c :keyword]) (rest b-map)))
      (is (some #(= % [:d :string]) (rest b-map)))
      (is (some #(= % [:e :boolean]) (rest b-map)))))

  (testing "m1 required, m2 optional — optional stripped, value used"
    (let [m1 [:map [:a :int]]
          m2 [:map [:a {:optional true} :string]]
          result (m/form (malli-patch m1 m2))]
      (is (some #(= % [:a :string]) (rest result)))
      (is (not (some #(= % [:a {:optional true} :string]) (rest result))))))

  (testing "m1 and m2 have same keys — m2 values win"
    (let [m1 [:map {:closed true} [:x :int] [:y :string]]
          m2 [:map {:closed true} [:x :keyword] [:y :boolean]]
          result (m/form (malli-patch m1 m2))]
      (is (= {:closed true} (second result)))
      (is (some #(= % [:x :keyword]) (rest result)))
      (is (some #(= % [:y :boolean]) (rest result))))))

(deftest malli-patch-empty-maps-test
  (testing "both empty maps — result is empty"
    (is (= :map (m/form (malli-patch [:map] [:map]))))))
