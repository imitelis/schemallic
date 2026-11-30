(ns schemallic.integration.schemallic.core.core-def-registry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [malli.registry :as mr]
   [schema.core :as s]
   [schemallic.core]
   [schemallic.gen :as g]
   [schemallic.malli :as malli])
  (:import
   [clojure.lang ExceptionInfo]
   [java.util Date]))

(def pos-int-type
  (m/-simple-schema {:type :pos-int :pred pos-int?}))

(def custom-registry
  (mr/composite-registry
   {:pos-int pos-int-type}
   malli/default-registry))

(deftest core-def-registry-no-default-registry-pollution-test
  (testing "schemallic's custom types (:number, :inst) stay out of malli's default registry"
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (m/validate :number 5)))
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (m/validate :inst (Date.))))
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (m/validate [:map [:n :number]] {:n 5}))))

  (testing "schemallic.malli/default-registry exposes custom types for raw malli/reitit coercion"
    (is (m/validate :number 5 {:registry malli/default-registry}))
    (is (m/validate :inst (Date.) {:registry malli/default-registry}))
    (is (m/validate [:map [:n :number]] {:n 5} {:registry malli/default-registry})))

  (testing "schemallic's own API resolves them via its composite registry"
    (is (malli/validate {:n s/Num} {:n 5}))
    (is (malli/validate {:d s/Inst} {:d (Date.)}))))

(deftest core-def-registry-custom-registry-honored-test
  (testing "validate resolves custom types only when the registry is passed"
    (is (malli/validate [:map [:q :pos-int]] {:q 5} custom-registry))
    (is (not (malli/validate [:map [:q :pos-int]] {:q -1} custom-registry)))
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (malli/validate [:map [:q :pos-int]] {:q 5}))))

  (testing "form and type resolve custom types with the custom registry"
    (is (= [:map [:q :pos-int]] (malli/form [:map [:q :pos-int]] custom-registry)))
    (is (= :map (malli/type [:map [:q :pos-int]] custom-registry))))

  (testing "gen-data honors the custom registry"
    (let [d (g/gen-data [:map [:q :pos-int]] nil 42 custom-registry)]
      (is (pos-int? (:q d)))
      (is (malli/validate [:map [:q :pos-int]] d custom-registry))))

  (testing "the custom registry composes over schemallic's own types through the API"
    (is (malli/validate {:n s/Num} {:n 5} custom-registry))
    (is (malli/validate [:map [:n :number]] {:n 5} custom-registry)))

  (testing "calling the API does not pollute malli's default registry"
    (is (malli/validate {:n s/Num} {:n 5}))
    (is (thrown-with-msg? ExceptionInfo #":malli.core/invalid-schema"
                          (m/validate :number 5)))))
