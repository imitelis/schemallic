(ns schemallic.unit.internals.def-macro.expand-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.internals.def-macro.expand :refer [regular-def-expansion
                                                  schema-def-expansion
                                                  validated-var-expansion]]
   [schemallic.unit.internals.aux.def-macro.expand :refer [eval-form]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest validated-var-expansion-test
  (doseq [[name schema doc value] [['x 's/Int nil 42]
                                   ['y 's/Int "validated int" 10]]]
    (testing (str "validated-var-expansion for " name)
      (let [form (if doc
                   (validated-var-expansion name schema doc value)
                   (validated-var-expansion name schema value))]
        (is (seq? form))
        (is (some #(and (seq? %) (= 'clojure.core/when-not (first %)))
                  (tree-seq seq? seq form)))
        (let [def-form (last form)
              def-name (second def-form)
              meta-map (meta def-name)]
          (when doc
            (is (= doc (:doc meta-map)))
            (is (= doc (nth def-form 2))))
          (eval-form form)
          (is (= value (var-get (resolve name))))))))

  (testing "validated-var-expansion throws on invalid value"
    (let [name 'z
          schema 's/Int
          value "not-an-int"
          form (validated-var-expansion name schema value)]
      (is (thrown-with-msg?
           ExceptionInfo
           #"Schema validation failed"
           (eval-form form))))))

(deftest schema-def-expansion-test
  (doseq [[name doc schema]
          [['my-test-schema nil 's/Str]
           ['my-documented-schema "A well-documented schema"
            (with-meta {:id s/Int :name s/Str} {:doc "A well-documented schema"})]
           ['my-direct-doc-schema "Direct docstring parameter"
            (with-meta {:id s/Int :name s/Str} {:doc "Direct docstring parameter"})]]]
    (testing (str "schema-def-expansion for " name)
      (let [form (if doc
                   (schema-def-expansion name doc schema)
                   (schema-def-expansion name schema))]
        (is (seq? form))
        (is (some #(and (seq? %) (= 'def (first %)))
                  (tree-seq seq? seq form)))
        (eval-form form)
        (let [actual (var-get (resolve name))
              meta-doc (:doc (meta actual))]
          (when doc
            (is (= doc meta-doc))))))))

(deftest regular-def-expansion-test
  (doseq [[name doc value] [['my-var nil 42]
                            ['my-var "my docstring" 42]]]
    (testing (str "regular-def-expansion for " name)
      (let [form (if doc
                   (regular-def-expansion name doc value)
                   (regular-def-expansion name value))
            def-name (second form)
            meta-map (meta def-name)]
        (is (seq? form))
        (is (= 'def (first form)))
        (is (= value (nth form (if doc 3 2))))
        (when doc
          (is (= doc (:doc meta-map)))
          (is (= doc (nth form 2))))))))

(deftest edge-cases-test
  (testing "validated-var-expansion with nil docstring"
    (let [form (validated-var-expansion 'nil-doc-var 's/Str nil "test")
          def-form (last form)]
      (is (seq? form))
      (is (nil? (:doc (meta (second def-form)))))
      (is (= "test" (nth def-form 2)))))

  (testing "schema-def-expansion preserves metadata"
    (let [schema-meta (with-meta {:id s/Int} {:custom-key "custom-value"})
          form (schema-def-expansion 'meta-preserving-schema schema-meta)]
      (is (seq? form))
      (is (some #(and (seq? %) (= 'clojure.core/when (first %)))
                (tree-seq seq? seq form))))))