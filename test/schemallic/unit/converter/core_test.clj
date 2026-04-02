(ns schemallic.unit.converter.core-test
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
   [schemallic.transforms.malli :refer [literal->malli]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest s->m-test
  (testing "dispatches to the right handler based on type"
    (let [p (s/pred odd?)]
      (is (= :handled-pred (with-redefs [handle-pred (fn [_] :handled-pred)]
                             (s->m p)))))

    (let [c (s/constrained s/Int pos?)]
      (is (= :handled-constrained (with-redefs [handle-constrained (fn [_ _] :handled-constrained)]
                                    (s->m c)))))

    (let [e (s/eq 42)]
      (is (= :handled-eq (with-redefs [handle-eq (fn [_] :handled-eq)]
                           (s->m e)))))

    (let [en (s/enum :a :b)]
      (is (= :handled-enum (with-redefs [handle-enum (fn [_] :handled-enum)]
                             (s->m en)))))

    (let [m (s/maybe s/Int)]
      (is (= :handled-maybe (with-redefs [handle-maybe (fn [_ _] :handled-maybe)]
                              (s->m m)))))

    (let [cs (s/conditional odd? s/Int even? s/Str)]
      (is (= :handled-cond (with-redefs [handle-conditional (fn [_ _] :handled-cond)]
                             (s->m cs)))))

    (let [dummy-fn (fn [x] x)]
      (is (= :handled-fn (with-redefs [handle-fn (fn [_] :handled-fn)]
                           (s->m dummy-fn)))))

    (let [r #"foo"]
      (is (= :handled-re (with-redefs [handle-re (fn [_] :handled-re)]
                           (s->m r)))))

    (let [st #{s/Int}]
      (is (= :handled-set (with-redefs [handle-set (fn [_ _] :handled-set)]
                            (s->m st)))))

    (let [v [s/Int s/Str]]
      (is (= :handled-vector (with-redefs [handle-vector (fn [_ _] :handled-vector)]
                               (s->m v)))))

    (let [mo {s/Int s/Str}]
      (is (= :handled-map-of (with-redefs [handle-map-of (fn [_ _] :handled-map-of)]
                               (s->m mo)))))

    (let [m {:a s/Int}]
      (is (= :handled-map (with-redefs [handle-map (fn [_ _] :handled-map)]
                            (s->m m))))))

  (testing "falls back to literal->malli for unhandled literals"
    (is (= :handled-literal (with-redefs [literal->malli (fn [_] :handled-literal)]
                              (s->m 42)))))

  (testing "primitive schemas"
    (is (= (s->m s/Str) :string))
    (is (= (s->m s/Int) :int))
    (is (= (s->m s/Bool) :boolean))
    (is (= (s->m s/Keyword) :keyword)))

  (testing "eq literal schemas"
    (is (= (s->m (s/eq 42)) [:= 42]))
    (is (= (s->m (s/eq "hello")) [:= "hello"]))
    (is (= (s->m (s/eq :foo)) [:= :foo])))

  (testing "maybe schemas"
    (is (= (s->m (s/maybe s/Str)) [:maybe :string]))
    (is (= (s->m (s/maybe s/Int)) [:maybe :int])))

  (testing "collections"
    (is (= (s->m [s/Int]) [:vector :int]))
    (is (= (s->m #{s/Str}) [:set :string]))
    (is (= (s->m [s/Int s/Bool s/Str]) [:tuple :int :boolean :string])))

  (testing "maps and nested maps"
    (let [schema {:name s/Str
                  (s/optional-key :age) s/Int
                  :user {:id s/Int :profile {:name s/Str}}}
          expected [:map
                    [:name :string]
                    [:age {:optional true} :int]
                    [:user [:map [:id :int] [:profile [:map [:name :string]]]]]]]
      (is (= (s->m schema) expected))))

  (testing "fallback literals"
    (is (= (s->m 42) [:= 42]))
    (is (= (s->m "hello") [:= "hello"]))
    (is (= (s->m true) [:= true]))
    (is (= (s->m :foo) [:= :foo]))
    (is (= (s->m [1 2 3]) [:= [1 2 3]]))))

(deftest schema->malli-test
  (testing "wraps primitive keywords in vector"
    (is (= [:= :int] (schema->malli :int)))
    (is (= [:= :string] (schema->malli :string))))

  (testing "preserves already wrapped or complex schemas"
    (is (= [:int :str] (schema->malli [:int :str])))

    (is (= [:map [:a [:= :int]]]
           (schema->malli {:a :int})))

    (is (= [:map [:user [:map [:id [:= :int]]]]]
           (schema->malli {:user {:id :int}}))))

  (testing "throws ex-info with schema and error info on unsupported input"
    (is (thrown-with-msg? ExceptionInfo
                          #"Schema conversion failed"
                          (schema->malli (Object.))))))
