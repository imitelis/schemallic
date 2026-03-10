(ns schemallic.integration.schemallic.core.models-valued-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-valued.core :refer [models-valued-sample]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]])
  (:import
   (clojure.lang Compiler$CompilerException)))

(deftest models-valued-validation-test

  (testing "Valid and invalid models are correctly evaluated"
    (doseq [[label valid-form invalid-form] @models-valued-sample]

      (testing (str "Valid: " label)
        (with-temp-ns
          (eval valid-form)
          (let [v (resolve (second valid-form))]
            (is (some? v))
            (is (true? (-> v meta :schemallic/validated-var))))))

      (testing (str "Invalid: " label)
        (with-temp-ns
          (is (thrown?
               Compiler$CompilerException
               (eval invalid-form))))))))
