(ns schemallic.unit.transforms.coercion-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.transforms.coercion :refer [build-coercion-transformer
                                           CoercionTransformer
                                           default-coercion-transformer
                                           default-malli-transformer]]
   [schemallic.types.registry :as registry]))

(def opts
  {:registry registry/default-malli-registry})

(deftest build-coercion-transformer-test
  (testing "builds via the protocol"
    (is (satisfies? CoercionTransformer default-coercion-transformer))
    (is (build-coercion-transformer default-coercion-transformer))
    (is (= {:id 42}
           (m/decode [:map [:id :int]]
                     {:id "42"} opts
                     (build-coercion-transformer default-coercion-transformer))))))

(deftest string-decoding-test
  (let [t default-malli-transformer]
    (testing "decodes string primitives"
      (is (= {:id 42} (m/decode [:map [:id :int]] {:id "42"} opts t)))
      (is (= {:n 3.14} (m/decode [:map [:n :number]] {:n "3.14"} opts t)))
      (is (= {:b true} (m/decode [:map [:b :boolean]] {:b "true"} opts t)))
      (is (= {:k :foo} (m/decode [:map [:k :keyword]] {:k "foo"} opts t)))
      (is (= {:s "a"} (m/decode [:map [:s :string]] {:s "a"} opts t))))))

(deftest custom-decoders-test
  (let [t default-malli-transformer]
    (testing "decodes uuid strings"
      (is (= {:id #uuid "550e8400-e29b-41d4-a716-446655440000"}
             (m/decode [:map [:id :uuid]]
                       {:id "550e8400-e29b-41d4-a716-446655440000"} opts t))))

    (testing "decodes inst strings"
      (is (= {:ts (java.time.Instant/parse "2024-01-01T00:00:00Z")}
             (m/decode [:map [:ts :inst]] {:ts "2024-01-01T00:00:00Z"} opts t))))

    (testing "leaves non-strings untouched"
      (is (= {:id #uuid "550e8400-e29b-41d4-a716-446655440000"}
             (m/decode [:map [:id :uuid]]
                       {:id #uuid "550e8400-e29b-41d4-a716-446655440000"} opts t)))
      (is (= {:ts (java.time.Instant/parse "2024-01-01T00:00:00Z")}
             (m/decode [:map [:ts :inst]]
                       {:ts (java.time.Instant/parse "2024-01-01T00:00:00Z")} opts t)))
      (is (= {:n 3.14} (m/decode [:map [:n :number]] {:n 3.14} opts t))))

    (testing "keeps invalid strings unchanged"
      (is (= {:id "not-a-uuid"}
             (m/decode [:map [:id :uuid]] {:id "not-a-uuid"} opts t)))
      (is (= {:ts "not-a-date"}
             (m/decode [:map [:ts :inst]] {:ts "not-a-date"} opts t)))
      (is (= {:n "not-a-number"}
             (m/decode [:map [:n :number]] {:n "not-a-number"} opts t))))))

(deftest default-value-transformer-test
  (let [t default-malli-transformer]
    (testing "fills in default values for absent keys"
      (is (= {:id 7}
             (m/decode [:map [:id {:default 7} :int]] {} opts t)))
      (is (= {:id 1 :flag true}
             (m/decode [:map [:id :int]
                        [:flag {:default true} :boolean]]
                       {:id 1} opts t))))))

(deftest collection-transformer-test
  (let [t default-malli-transformer]
    (testing "decodes collection elements"
      (is (= {:ids [1 2 3]}
             (m/decode [:map [:ids [:vector :int]]] {:ids ["1" "2" "3"]} opts t)))
      (is (= {:m {:a 1 :b 2}}
             (m/decode [:map [:m [:map [:a :int]
                                  [:b :int]]]]
                       {:m {:a "1" :b "2"}} opts t))))))

(deftest strip-extra-keys-test
  (let [t default-malli-transformer]
    (testing "strips keys not in the schema"
      (is (= {:id 1}
             (m/decode [:map [:id :int]] {:id 1 :extra 2} opts t))))))

(deftest custom-transformer-test
  (let [t default-malli-transformer]
    (testing "combines all transforms together"
      (is (= {:id 42 :name "Bob" :active true}
             (m/decode [:map [:id :int]
                        [:name :string]
                        [:active :boolean]]
                       {:id "42" :name "Bob" :active "true" :junk "x"}
                       opts t))))))

(deftest default-malli-transformer-test
  (testing "is built once and reused as a constant"
    (is (identical? default-malli-transformer default-malli-transformer)))

  (testing "decodes identically to a freshly built transformer"
    (is (= {:id 42}
           (m/decode [:map [:id :int]]
                     {:id "42"} opts default-malli-transformer)))
    (is (= {:id 42}
           (m/decode [:map [:id :int]]
                     {:id "42"} opts
                     (build-coercion-transformer default-coercion-transformer))))))
