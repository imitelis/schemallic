(ns schemallic.schemallic.models-valued-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-valued.core :refer [models-valued-sample]])
  (:import
   (clojure.lang Compiler$CompilerException)))

(deftest models-valued-validation-test
  (testing "Valid and invalid valued schemas"
    (doseq [[label valid-var invalid-form] @models-valued-sample]
      (testing (str "Valid: " label)
        (is (some? (var-get valid-var)))
        (is (-> valid-var meta :schemallic/validated-var)))

      (testing (str "Invalid: " label)
        (is (thrown?
             Compiler$CompilerException
             (eval invalid-form)))))))