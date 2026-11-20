(ns schemallic.integration.schemallic.core.core-def-valued-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-valued.core :refer [models-valued-sample]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]])
  (:import
   (clojure.lang Compiler$CompilerException)))

(deftest core-def-valued-validation-and-definition-test
  (testing "s/def with value validates and defines var"
    (doseq [[label valid-form invalid-form] @models-valued-sample]

      (testing (str label " - valid value is accepted and var is defined")
        (with-temp-ns
          (eval valid-form)
          (let [v (resolve (second valid-form))]
            (is (var? v))
            (is (-> v meta :schemallic/var)))))

      (testing (str label " - valid value is stored correctly")
        (with-temp-ns
          (eval valid-form)
          (let [v (resolve (second valid-form))
                expected (last valid-form)]
            (is (= expected @v)
                (str label " var value should match")))))

      (testing (str label " - invalid value throws at compile time")
        (with-temp-ns
          (is (thrown?
               Compiler$CompilerException
               (eval invalid-form))))))))

(deftest core-def-valued-metadata-preservation-test
  (testing "metadata on valued vars survives macro expansion"
    (doseq [[label valid-form] @models-valued-sample
            :let [sym-meta (meta (second valid-form))
                  docstring (when (string? (nth valid-form 2)) (nth valid-form 2))]
            :when (or sym-meta docstring)]

      (testing (str label " - docstring and symbol metadata preserved on var")
        (with-temp-ns
          (eval valid-form)
          (let [var-meta (meta (resolve (second valid-form)))
                expected-doc (or docstring (:doc sym-meta))]
            (when expected-doc
              (is (= expected-doc (:doc var-meta))
                  (str label " :doc should be preserved")))
            (doseq [[k v] (dissoc sym-meta :doc)]
              (is (= v (get var-meta k))
                  (str label " metadata " k " should be preserved")))))))))
