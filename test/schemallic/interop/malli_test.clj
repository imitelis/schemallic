(ns schemallic.interop.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.interop.malli :refer [literal->malli]]) 
  (:import
   [java.io File]
   [java.util Date]))

(deftest test-literal->malli
  (testing "simple scalar literals"
    (is (= (literal->malli 42) [:= 42]))
    (is (= (literal->malli 3.14) [:= 3.14]))
    (is (= (literal->malli "hello") [:= "hello"]))
    (is (= (literal->malli true) [:= true]))
    (is (= (literal->malli false) [:= false]))
    (is (= (literal->malli :foo) [:= :foo]))
    (is (= (literal->malli 'bar) [:= 'bar]))
    (is (= (literal->malli nil) [:= nil])))

  (testing "pure literal collections"
    (testing "pure literal vectors"
      (is (= (literal->malli [1 2 3]) [:= [1 2 3]]))
      (is (= (literal->malli ["a" "b" "c"]) [:= ["a" "b" "c"]]))
      (is (= (literal->malli [1 "hello" :key true]) [:= [1 "hello" :key true]]))
      (is (= (literal->malli []) [:= []])))

    (testing "pure literal sets"
      (is (= (literal->malli #{1 2 3}) [:= #{1 2 3}]))
      (is (= (literal->malli #{"a" "b"}) [:= #{"a" "b"}]))
      (is (= (literal->malli #{:a :b :c}) [:= #{:a :b :c}]))
      (is (= (literal->malli #{}) [:= #{}])))

    (testing "pure literal maps"
      (is (= (literal->malli {:a 1 :b 2}) [:= {:a 1 :b 2}]))
      (is (= (literal->malli {"key" "value"}) [:= {"key" "value"}]))
      (is (= (literal->malli {1 "one" 2 "two"}) [:= {1 "one" 2 "two"}]))
      (is (= (literal->malli {}) [:= {}]))))

  (testing "mixed schema/literal collections should throw"
    (testing "vectors with schemas"
      (is (thrown? Exception (literal->malli [s/Str "literal-string"])))
      (is (thrown? Exception (literal->malli [s/Str s/Int 42])))
      (is (thrown? Exception (literal->malli ["hello" s/Bool]))))

    (testing "sets with schemas"
      (is (thrown? Exception (literal->malli #{s/Str s/Int})))
      (is (thrown? Exception (literal->malli #{:a s/Bool})))
      (is (thrown? Exception (literal->malli #{s/Uuid "literal"}))))

    (testing "maps with schema keys or values"
      (is (thrown? Exception (literal->malli {s/Str "value"})))
      (is (thrown? Exception (literal->malli {:key s/Int})))
      (is (thrown? Exception (literal->malli {s/Keyword s/Str}))))

    (testing "collections with functions"
      (is (thrown? Exception (literal->malli [pos? neg?])))
      (is (thrown? Exception (literal->malli #{string? number?})))
      (is (thrown? Exception (literal->malli {:key pos?}))))

    (testing "collections with Java classes"
      (is (thrown? Exception (literal->malli [String Integer])))
      (is (thrown? Exception (literal->malli #{String Boolean})))
      (is (thrown? Exception (literal->malli {:key String})))))

  (testing "unsupported types should throw"
    (is (thrown? Exception (literal->malli (Date.))))
    (is (thrown? Exception (literal->malli (File. "test"))))))