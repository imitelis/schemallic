(ns schemallic.unit.converter.protocol-test
  (:require
   [clojure.test :refer [deftest is testing use-fixtures]]
   [schema.core :as s]
   [schemallic.converter.core]
   [schemallic.converter.protocol :as p]))

(defn with-default-snapshot
  "Restore the default-converter atom after each test so swapped
   implementations never leak into other test namespaces."
  [f]
  (let [original @p/default-converter]
    (try
      (f)
      (finally
        (reset! p/default-converter original)))))

(use-fixtures :each with-default-snapshot)

(deftest default-converter-wiring-test
  (testing "default-converter is installed once converter.core is loaded"
    (is (some? @p/default-converter))
    (is (satisfies? p/SchemallicConverter @p/default-converter))))

(deftest convert-delegation-test
  (testing "convert converts schema objects through the default instance"
    (is (= [:int] (p/convert s/Int)))
    (is (= [:string] (p/convert s/Str))))
  (testing "convert is convert-schema on the default instance"
    (is (= (p/convert {:a s/Int})
           (p/convert-schema @p/default-converter {:a s/Int})))))

(deftest wrap-delegation-test
  (testing "wrap is wrap-primitives on the default instance"
    (is (= (p/wrap [:int])
           (p/wrap-primitives @p/default-converter [:int])))))

(deftest custom-implementation-test
  (testing "a custom SchemallicConverter is honored end-to-end"
    (reset! p/default-converter
            (reify p/SchemallicConverter
              (convert-schema [_ _] [:custom])
              (wrap-primitives [_ m] (conj m :wrapped))))
    (is (= [:custom] (p/convert s/Int)))
    (is (= [:custom :wrapped] (p/wrap [:custom])))))

(deftest implementation-swap-test
  (testing "swapping the default converter changes wrapper behavior"
    (reset! p/default-converter
            (reify p/SchemallicConverter
              (convert-schema [_ _] :swapped)
              (wrap-primitives [_ m] m)))
    (is (= :swapped (p/convert s/Int)))))
