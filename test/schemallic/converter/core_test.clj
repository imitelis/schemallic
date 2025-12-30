(ns schemallic.converter.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.converter.core :refer [s->m schema->malli]]
   [schemallic.converter.handlers :refer [handle-conditional
                                          handle-constrained handle-enum
                                          handle-eq handle-fn handle-map
                                          handle-map-of handle-maybe
                                          handle-pred handle-re handle-set
                                          handle-vector]]
   [schemallic.interop.malli :refer [literal->malli]]
   [schemallic.predicates.schema :refer [valid-element?]]
   [schemallic.utils.converter :refer [dummy-fn]]))

(deftest valid-element?-test
  (testing "valid-element? correctly identifies schema elements"
    (is (true? (valid-element? s/Int)))
    (is (false? (valid-element? "not-a-schema")))))

(deftest s->m-type-dispatch
  (testing "Dispatches to the right handler based on type"
    ;; Predicate
    (let [p (s/pred odd?)]
      (is (= :handled-pred (with-redefs [handle-pred (fn [_] :handled-pred)]
                             (s->m p)))))

    ;; Constrained
    (let [c (s/constrained s/Int pos?)]
      (is (= :handled-constrained (with-redefs [handle-constrained (fn [_ _] :handled-constrained)]
                                    (s->m c)))))

    ;; EqSchema
    (let [e (s/eq 42)]
      (is (= :handled-eq (with-redefs [handle-eq (fn [_] :handled-eq)]
                           (s->m e)))))

    ;; EnumSchema
    (let [en (s/enum :a :b)]
      (is (= :handled-enum (with-redefs [handle-enum (fn [_] :handled-enum)]
                             (s->m en)))))

    ;; Maybe
    (let [m (s/maybe s/Int)]
      (is (= :handled-maybe (with-redefs [handle-maybe (fn [_ _] :handled-maybe)]
                              (s->m m)))))

    ;; ConditionalSchema
    (let [cs (s/conditional odd? s/Int even? s/Str)]
      (is (= :handled-cond (with-redefs [handle-conditional (fn [_ _] :handled-cond)]
                             (s->m cs)))))

    ;; Function
    (is (= :handled-fn (with-redefs [handle-fn (fn [_] :handled-fn)]
                         (s->m dummy-fn))))

    ;; Regex
    (let [r #"foo"]
      (is (= :handled-re (with-redefs [handle-re (fn [_] :handled-re)]
                           (s->m r)))))

    ;; Single-element set
    (let [st #{s/Int}]
      (is (= :handled-set (with-redefs [handle-set (fn [_ _] :handled-set)]
                            (s->m st)))))

    ;; Vector
    (let [v [s/Int s/Str]]
      (is (= :handled-vector (with-redefs [handle-vector (fn [_ _] :handled-vector)]
                               (s->m v)))))

    ;; Map-of
    (let [mo {s/Int s/Str}]
      (is (= :handled-map-of (with-redefs [handle-map-of (fn [_ _] :handled-map-of)]
                               (s->m mo)))))

    ;; Map
    (let [m {:a s/Int}]
      (is (= :handled-map (with-redefs [handle-map (fn [_ _] :handled-map)]
                            (s->m m)))))))

(deftest s->m-literal-fallback
  (testing "Falls back to literal->malli for unhandled literals"
    (is (= :handled-literal (with-redefs [literal->malli (fn [_] :handled-literal)]
                              (s->m 42))))))

(deftest schema->malli-wrapper
  (testing "Wraps primitive keywords in vector"
    (is (= [:= :int] (schema->malli :int))))

  (testing "Does not wrap vectors or maps"
    (is (= [:int :str] (schema->malli [:int :str])))
    (is (= [:map [:a [:= :int]]] (schema->malli {:a :int}))))

  (testing "Throws ex-info with schema & error info on failure"
    (is (thrown-with-msg? clojure.lang.ExceptionInfo
                          #"Schema conversion failed"
                          (schema->malli (Object.))))))
