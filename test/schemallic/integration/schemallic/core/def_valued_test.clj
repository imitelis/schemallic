(ns schemallic.integration.schemallic.core.def-valued-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-valued.core :refer [models-valued-sample]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]])
  (:import
   (clojure.lang Compiler$CompilerException)))

(deftest def-valued-test
  (testing "s/def with value validates and defines var"
    (doseq [[label valid-form invalid-form] @models-valued-sample]

      (testing (str label " - valid value is accepted and var is defined")
        (with-temp-ns
          (eval valid-form)
          (let [v (resolve (second valid-form))]
            (is (some? v))
            (is (true? (-> v meta :schemallic/var))))))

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

(deftest def-valued-metadata-test
  (testing "metadata on valued vars survives macro expansion"
    (doseq [[label valid-form] @models-valued-sample
            :let [sym-meta (meta (second valid-form))]
            :when sym-meta]

      (testing (str label " - :schemallic/var flag is set")
        (with-temp-ns
          (eval valid-form)
          (let [v (resolve (second valid-form))]
            (is (true? (-> v meta :schemallic/var))))))

      (testing (str label " - :doc from symbol metadata preserved on var")
        (with-temp-ns
          (eval valid-form)
          (let [v (resolve (second valid-form))
                var-meta (meta v)
                sym-doc (:doc sym-meta)]
            (when sym-doc
              (is (some? (:doc var-meta))
                  (str label " :doc should be present on var")))))))))
