(ns schemallic.integration.core.core-def-registry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as mc]
   [schema.core :as s]
   [schemallic.core]
   [schemallic.gen :as g]
   [schemallic.malli :as m])
  (:import
   [clojure.lang ExceptionInfo]
   [java.util Date]))

(deftest core-def-registry-no-default-registry-pollution-test
  (testing "schemallic's custom types (:number, :inst) stay out of malli's default registry"
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (mc/validate :number 5)))
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (mc/validate :inst (Date.))))
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (mc/validate [:map [:n :number]] {:n 5})))

    (testing "schemallic.malli/default-registry exposes custom types for raw malli/reitit coercion"
      (is (mc/validate :number 5 {:registry m/default-registry}))
      (is (mc/validate :inst (Date.) {:registry m/default-registry}))
      (is (mc/validate [:map [:n :number]] {:n 5} {:registry m/default-registry})))

    (testing "schemallic's own API resolves them via its composite registry"
      (is (m/validate {:n s/Num} {:n 5}))
      (is (m/validate {:d s/Inst} {:d (Date.)})))))

(deftest core-def-registry-custom-registry-honored-test
  (let [pos-int-type (mc/-simple-schema {:type :pos-int :pred pos-int?})
        custom-registry (m/composite-registry {:pos-int pos-int-type} m/default-registry)]

    (testing "validate resolves custom types only when the registry is passed"
      (is (m/validate [:map [:q :pos-int]] {:q 5} custom-registry))
      (is (not (m/validate [:map [:q :pos-int]] {:q -1} custom-registry)))
      (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                            (m/validate [:map [:q :pos-int]] {:q 5}))))

    (testing "form and type resolve custom types with the custom registry"
      (is (= [:map [:q :pos-int]] (m/form [:map [:q :pos-int]] custom-registry)))
      (is (= :map (m/type [:map [:q :pos-int]] custom-registry))))

    (testing "gen-data honors the custom registry"
      (let [d (g/gen-data [:map [:q :pos-int]] nil 42 custom-registry)]
        (is (pos-int? (:q d)))
        (is (m/validate [:map [:q :pos-int]] d custom-registry))))

    (testing "the custom registry composes over schemallic's own types through the API"
      (is (m/validate {:n s/Num} {:n 5} custom-registry))
      (is (m/validate [:map [:n :number]] {:n 5} custom-registry)))

    (testing "calling the API does not pollute malli's default registry"
      (is (m/validate {:n s/Num} {:n 5}))
      (is (not (m/validate :number 5))))))

(deftest core-def-registry-custom-registry-composition-test
  (let [pos-int-type (mc/-simple-schema {:type :pos-int :pred pos-int?})
        custom-registry (m/composite-registry {:pos-int pos-int-type} m/default-registry)
        schema [:map
                [:q :pos-int]
                [:n :number]
                [:d :inst]]
        data {:q 5
              :n 10
              :d (Date.)}]

    (testing "custom and schemallic types coexist in the same schema"
      (is (m/validate schema data custom-registry))
      (is (not (m/validate schema (assoc data :q -1) custom-registry))))

    (testing "composite registry can be consumed directly by malli"
      (is (mc/validate schema data {:registry custom-registry}))
      (is (not (mc/validate schema (assoc data :q -1)
                            {:registry custom-registry}))))

    (testing "composite registry preserves schemallic types for raw malli consumers"
      (is (mc/validate :number 10 {:registry custom-registry}))
      (is (mc/validate :inst (Date.) {:registry custom-registry})))))
