(ns schemallic.unit.converter.cache-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.cache :as cache]))

(deftest identity-key-test
  (testing "keys with the same value are equal with equal hash codes"
    (let [v (Object.)
          a (cache/identity-key v)
          b (cache/identity-key v)]
      (is (= a b))
      (is (= (hash a) (hash b)))))
  (testing "keys with distinct values are not equal"
    (is (not= (cache/identity-key (Object.))
              (cache/identity-key (Object.)))))
  (testing "distinct but structurally equal schemas are different keys"
    (is (not= (cache/identity-key {:a 1})
              (cache/identity-key {:a 1})))))

(deftest cached?-test
  (let [cache (cache/new-cache)
        v     (Object.)]
    (is (false? (cache/cached? cache v)))
    (cache/store! cache v nil)
    (is (true? (cache/cached? cache v)))
    (is (false? (cache/cached? cache (Object.))))))

(deftest max-cache-size-test
  (is (pos? cache/max-cache-size)))

(deftest new-cache-test
  (testing "returns an empty identity-keyed cache"
    (is (= {} @(cache/new-cache)))))

(deftest lookup-test
  (let [cache (cache/new-cache)]
    (testing "returns nil on a miss"
      (is (nil? (cache/lookup cache (Object.)))))
    (testing "returns the stored result by identity"
      (let [v (Object.)
            result (cache/store! cache v :stored)]
        (is (= :stored (cache/lookup cache v)))
        (is (= result (cache/lookup cache v)))))
    (testing "does not conflate distinct but equal values"
      (cache/store! cache {:a 1} :first)
      (is (nil? (cache/lookup cache {:a 1}))))))

(deftest store!-test
  (let [cache (cache/new-cache)]
    (testing "returns the stored result"
      (is (= :result (cache/store! cache (Object.) :result))))
    (testing "stores under value identity"
      (let [v (Object.)]
        (cache/store! cache v :stored)
        (is (= :stored (cache/lookup cache v))))))
  (testing "evicts entries once max-cache-size is reached"
    (with-redefs [cache/max-cache-size 4]
      (let [cache (cache/new-cache)]
        (dotimes [i 20]
          (cache/store! cache (Object.) i))
        (is (<= (count @cache) 4))))))

(deftest cached-test
  (testing "computes and stores on a miss, reuses on a hit"
    (let [cache (cache/new-cache)
          schema {:a 1}
          result (cache/cached cache identity schema)]
      (is (identical? result (cache/cached cache identity schema)))))
  (testing "distinct but equal values are computed independently"
    (let [cache (cache/new-cache)]
      (is (= (cache/cached cache identity {:a 1})
             (cache/cached cache identity {:a 1})))
      (is (not (identical? (cache/cached cache identity {:a 1})
                           (cache/cached cache identity {:a 1}))))))
  (testing "failures are not cached"
    (let [cache (cache/new-cache)
          v     (Object.)
          boom  (fn [_] (throw (ex-info "boom" {})))]
      (is (thrown? clojure.lang.ExceptionInfo (cache/cached cache boom v)))
      (is (false? (cache/cached? cache v)))))

  (testing "nil and false results are cached"
    (let [cache (cache/new-cache)
          nil-v (Object.)
          false-v (Object.)
          calls (atom [])
          nil-f (fn [_] (swap! calls conj :nil) nil)
          false-f (fn [_] (swap! calls conj :false) false)]
      (is (nil? (cache/cached cache nil-f nil-v)))
      (is (nil? (cache/cached cache nil-f nil-v)))
      (is (= [:nil] @calls))
      (reset! calls [])
      (is (false? (cache/cached cache false-f false-v)))
      (is (false? (cache/cached cache false-f false-v)))
      (is (= [:false] @calls)))))
