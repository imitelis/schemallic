(ns schemallic.unit.internals.def-macro.parse-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.internals.def-macro.parse :refer [parse-def-args]]
   [schemallic.types.schema :refer [DefArgs]]))

(deftest parse-validated-var-test
  (testing "validated variable without docstring"
    (let [m (parse-def-args '(my-var :- s/Int 42))]
      (is (= :validated-var (:kind m)))
      (is (= 'my-var (:name m)))
      (is (nil? (:doc m)))
      (is (= 's/Int (:schema m)))
      (is (= 42 (:value m)))))

  (testing "validated variable with docstring"
    (let [m (parse-def-args '(my-var "doc" :- s/Int 42))]
      (is (= :validated-var (:kind m)))
      (is (= 'my-var (:name m)))
      (is (= "doc" (:doc m)))
      (is (= 's/Int (:schema m)))
      (is (= 42 (:value m)))))

  (testing "validated variable with trailing docstring"
    (let [m (parse-def-args '(my-var :- s/Int "doc" 42))]
      (is (= :validated-var (:kind m)))
      (is (= 'my-var (:name m)))
      (is (= "doc" (:doc m)))
      (is (= 's/Int (:schema m)))
      (is (= 42 (:value m))))))

(deftest parse-schema-def-test
  (testing "schema definition without docstring"
    (let [m (parse-def-args '(User {:id s/Int}))]
      (is (= :schema-def (:kind m)))
      (is (= 'User (:name m)))
      (is (nil? (:doc m)))
      (is (= {:id 's/Int} (:schema m)))
      (is (nil? (:value m)))))

  (testing "schema definition with docstring"
    (let [m (parse-def-args '(User "doc" {:id s/Int}))]
      (is (= :schema-def (:kind m)))
      (is (= 'User (:name m)))
      (is (= "doc" (:doc m)))
      (is (= {:id 's/Int} (:schema m)))
      (is (nil? (:value m))))))

(deftest parse-regular-def-test
  (testing "regular variable with docstring"
    (let [m (parse-def-args '(my-val "A plain value" 42))]
      (is (= :regular-def (:kind m)))
      (is (= 'my-val (:name m)))
      (is (= "A plain value" (:doc m)))
      (is (= 42 (:value m)))
      (is (nil? (:schema m))))))

(deftest parse-metadata-test
  (testing "metadata on the name symbol is preserved"
    (let [m (parse-def-args (list (with-meta 'my-var {:doc {:type :string}})
                                  :- 's/Int 42))]
      (is (= {:doc {:type :string}} (:sym-meta m)))
      (is (= {:doc {:type :string}} (meta (:name m))))))

  (testing "metadata on the schema value is captured"
    (let [m (parse-def-args (list 'User (with-meta {:id 's/Int} {:closed true})))]
      (is (= {:closed true} (:schema-meta m)))
      (is (= {:closed true} (meta (:schema m)))))))

(deftest parse-invalid-test
  (testing "unsupported shapes throw ex-info with a clear message"
    (doseq [args ['(foo)
                  '(foo 1 2 3)
                  '()]
            :let [caught (try (parse-def-args args)
                              (catch Exception e e))]]
      (is (instance? clojure.lang.ExceptionInfo caught)
          (str (pr-str args) " should throw"))
      (is (re-find #"Invalid def syntax" (ex-message caught))))))

(deftest parse-def-args-conforms-test
  (testing "every supported shape conforms to DefArgs"
    (doseq [args ['(my-var :- s/Int 42)
                  '(my-var "doc" :- s/Int 42)
                  '(my-var :- s/Int "doc" 42)
                  '(User {:id s/Int})
                  '(User "doc" {:id s/Int})
                  '(my-val "A plain value" 42)]]
      (let [m (parse-def-args args)]
        (is (= m (s/validate DefArgs m))
            (str (pr-str args) " should conform to DefArgs"))))))
