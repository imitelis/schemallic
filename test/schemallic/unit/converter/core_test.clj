(ns schemallic.unit.converter.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :refer [s->m schema->malli]]
   [schemallic.converter.handlers :refer [handle-both* handle-conditional*
                                          handle-constrained* handle-either*
                                          handle-enum* handle-eq* handle-fn*
                                          handle-map* handle-map-of* handle-maybe*
                                          handle-pred* handle-re* handle-set*
                                          handle-vector*]]
   [schemallic.core :as s]
   [schemallic.internals.def-macro.registry :refer [lookup-schema]]
   [schemallic.transforms.malli :refer [data->malli literal->malli]]
   [schemallic.unit.converter.aux.handlers :refer [RecursiveTree]])
  (:import
   [clojure.lang ExceptionInfo]
   [java.time Instant]
   [java.util Date UUID]))

(declare SelfRef)
(s/def SelfRef {:value s/Int :children [(s/recursive #'SelfRef)]})

(deftest s->m-dispatch-test
  (testing "dispatches to the right handler based on type"
    (let [pred-schema (s/pred odd?)]
      (is (= :handled-pred (with-redefs [handle-pred* (fn [_schema] :handled-pred)]
                             (s->m pred-schema)))))
    (let [constrained-schema (s/constrained s/Int pos?)]
      (is (= :handled-constrained (with-redefs [handle-constrained* (fn [_schema _f] :handled-constrained)]
                                    (s->m constrained-schema)))))
    (let [eq-schema (s/eq 42)]
      (is (= :handled-eq (with-redefs [handle-eq* (fn [_schema] :handled-eq)]
                           (s->m eq-schema)))))
    (let [enum-schema (s/enum :a :b)]
      (is (= :handled-enum (with-redefs [handle-enum* (fn [_schema] :handled-enum)]
                             (s->m enum-schema)))))
    (let [maybe-schema (s/maybe s/Int)]
      (is (= :handled-maybe (with-redefs [handle-maybe* (fn [_schema _f] :handled-maybe)]
                              (s->m maybe-schema)))))
    (let [conditional-schema (s/conditional odd? s/Int even? s/Str)]
      (is (= :handled-cond (with-redefs [handle-conditional* (fn [_schema _f] :handled-cond)]
                             (s->m conditional-schema)))))
    (let [either-schema (s/either s/Str s/Int)]
      (is (= :handled-either (with-redefs [handle-either* (fn [_schema _f] :handled-either)]
                               (s->m either-schema)))))
    (let [both-schema (s/both s/Str (s/pred pos?))]
      (is (= :handled-both (with-redefs [handle-both* (fn [_schema _f] :handled-both)]
                             (s->m both-schema)))))
    (let [dummy-fn (fn [x] x)]
      (is (= :handled-fn (with-redefs [handle-fn* (fn [_schema] :handled-fn)]
                           (s->m dummy-fn)))))
    (let [regex-pattern #"foo"]
      (is (= :handled-re (with-redefs [handle-re* (fn [_schema] :handled-re)]
                           (s->m regex-pattern)))))
    (let [set-schema #{s/Int}]
      (is (= :handled-set (with-redefs [handle-set* (fn [_schema _f] :handled-set)]
                            (s->m set-schema)))))
    (let [vector-schema [s/Int s/Str]]
      (is (= :handled-vector (with-redefs [handle-vector* (fn [_schema _f] :handled-vector)]
                               (s->m vector-schema)))))
    (let [map-of-schema {s/Int s/Str}]
      (is (= :handled-map-of (with-redefs [handle-map-of* (fn [_schema _f] :handled-map-of)]
                               (s->m map-of-schema)))))
    (let [map-schema {:a s/Int}]
      (is (= :handled-map (with-redefs [handle-map* (fn [_schema _f] :handled-map)]
                            (s->m map-schema))))))
  (testing "falls back to literal->malli for unhandled literals"
    (is (= :handled-literal (with-redefs [literal->malli (fn [_schema] :handled-literal)]
                              (s->m 42))))))

(deftest s->m-conversion-test
  (testing "primitive schemas"
    (is (= (s->m s/Str) [:string]))
    (is (= (s->m s/Int) [:int]))
    (is (= (s->m s/Bool) [:boolean]))
    (is (= (s->m s/Keyword) [:keyword])))
  (testing "eq literal schemas"
    (is (= (s->m (s/eq 42)) [:= 42]))
    (is (= (s->m (s/eq "hello")) [:= "hello"]))
    (is (= (s->m (s/eq :foo)) [:= :foo])))
  (testing "maybe schemas"
    (is (= (s->m (s/maybe s/Str)) [:maybe [:string]]))
    (is (= (s->m (s/maybe s/Int)) [:maybe [:int]])))
  (testing "collections"
    (is (= (s->m [s/Int]) [:vector [:int]]))
    (is (= (s->m #{s/Str}) [:set [:string]]))
    (is (= (s->m [s/Int s/Bool s/Str]) [:tuple [:int] [:boolean] [:string]])))
  (testing "maps and nested maps"
    (let [schema {:name s/Str
                  (s/optional-key :age) s/Int
                  :user {:id s/Int :profile {:name s/Str}}}
          expected [:map {:closed true}
                    [:name [:string]]
                    [:age {:optional true} [:int]]
                    [:user [:map {:closed true} [:id [:int]] [:profile [:map {:closed true} [:name [:string]]]]]]]]
      (is (= (s->m schema) expected))))
  (testing "sole optional-key entry — not misrouted as map-of"
    (is (= (s->m {(s/optional-key :actions) []})
           [:map {:closed true} [:actions {:optional true} [:vector]]]))
    (is (= (s->m {(s/optional-key :name) s/Str})
           [:map {:closed true} [:name {:optional true} [:string]]]))
    (is (= (s->m {(s/optional-key :x) s/Int (s/optional-key :y) s/Bool})
           [:map {:closed true} [:x {:optional true} [:int]] [:y {:optional true} [:boolean]]])))
  (testing "fallback literals"
    (is (= (s->m 42) [:= 42]))
    (is (= (s->m "hello") [:= "hello"]))
    (is (= (s->m true) [:= true]))
    (is (= (s->m :foo) [:= :foo]))
    (is (= (s->m [1 2 3]) [:= [1 2 3]])))
  (testing "deprecated either"
    (is (= (s->m (s/either s/Str s/Int)) [:or [:string] [:int]]))
    (is (= (s->m (s/either s/Bool s/Keyword)) [:or [:boolean] [:keyword]])))
  (testing "deprecated both"
    (let [result (s->m (s/both s/Str (s/pred #(> (count %) 0))))]
      (is (= :and (first result)))
      (is (= [:string] (second result)))
      (is (= :fn (ffirst (nnext result))))
      (is (fn? (second (first (nnext result))))))))

(deftest recursive-schema-conversion-test
  (testing "self-recursive map schema becomes a validating [:schema ...] form"
    (let [m-schema (schema->malli RecursiveTree)]
      (is (m/validate m-schema {:value 1 :children []}))
      (is (m/validate m-schema {:value 1 :children [{:value 2 :children [{:value 3 :children []}]}]}))
      (is (not (m/validate m-schema {:value "x" :children []})))
      (is (not (m/validate m-schema {:value 1 :children [:not-a-tree]})))
      (is (m/validate m-schema {:value 1 :children [{:value 2 :children []}]}))))

  (testing "schemallic s/def registers a self-contained recursive schema"
    (let [m-schema (lookup-schema 'SelfRef)]
      (is (some? m-schema))
      (is (m/validate m-schema {:value 1 :children [{:value 2 :children []}]}))
      (is (not (m/validate m-schema {:value "x"}))))
    (is (m/validate (schema->malli SelfRef)
                    {:value 1 :children [{:value 2 :children [{:value 3 :children []}]}]}))))

(deftest schema->malli-test
  (testing "wraps primitive keywords in vector"
    (is (= [:= :int] (schema->malli :int)))
    (is (= [:= :string] (schema->malli :string))))

  (testing "preserves already wrapped or complex schemas"
    (is (= [:int :str] (schema->malli [:int :str])))

    (is (= [:map {:closed true} [:a [:= :int]]]
           (schema->malli {:a :int})))

    (is (= [:map {:closed true} [:user [:map {:closed true} [:id [:= :int]]]]]
           (schema->malli {:user {:id :int}}))))

  (testing "throws ex-info with schema and error info on unsupported input"
    (is (thrown-with-msg? ExceptionInfo
                          #"Schema conversion failed"
                          (schema->malli (Object.))))))

(deftest schema->malli-error-test
  (testing "throws with improved error message including type info"
    (let [obj (Object.)]
      (try
        (schema->malli obj)
        (is false "Expected exception")
        (catch Exception e
          (is (instance? ExceptionInfo e))
          (is (re-find #"Schema conversion failed" (.getMessage e)))
          (is (= obj (-> e ex-data :schema)))
          (is (instance? Exception (.getCause e)))))))

  (testing "includes cause and type info"
    (let [obj (Object.)]
      (try
        (schema->malli obj)
        (is false "Expected exception")
        (catch Exception e
          (is (= java.lang.Object (-> e ex-data :type))))))))

(deftest data->malli-test
  (testing "primitives"
    (is (= (data->malli 42) [:= 42]))
    (is (= (data->malli "hello") [:= "hello"]))
    (is (= (data->malli :foo) [:= :foo]))
    (is (= (data->malli true) [:= true]))
    (is (= (data->malli false) [:= false]))
    (is (= (data->malli 'sym) [:= 'sym])))

  (testing "nil"
    (is (= (data->malli nil) [:nil])))

  (testing "empty collections"
    (is (= (data->malli {}) [:map {:closed true}]))
    (is (= (data->malli []) [:tuple]))
    (is (= (data->malli #{}) [:set {:min 0 :max 0} [:enum]])))

  (testing "simple map"
    (is (= (data->malli {:a 1 :b "two"})
           [:map {:closed true} [:a [:= 1]] [:b [:= "two"]]])))

  (testing "nested map"
    (is (= (data->malli {:user {:name "Alice" :age 30}})
           [:map {:closed true} [:user [:map {:closed true} [:name [:= "Alice"]] [:age [:= 30]]]]])))

  (testing "vector"
    (is (= (data->malli [1 2 3])
           [:tuple [:= 1] [:= 2] [:= 3]])))

  (testing "vector with nil"
    (is (= (data->malli ["a" nil])
           [:tuple [:= "a"] [:nil]])))

  (testing "single element set"
    (is (= (data->malli #{42})
           [:set {:min 1 :max 1} [:= 42]])))

  (testing "multi element set"
    (let [result (data->malli #{:a :b :c})]
      (is (= :set (first result)))
      (is (= {:min 3 :max 3} (second result)))
      (is (= :enum (first (nth result 2))))
      (is (= #{:a :b :c} (set (rest (nth result 2)))))))

  (testing "nested structures"
    (let [result (data->malli {:id 1
                               :tags #{:a :b}
                               :items [{:x 10} nil]})]
      (is (= (first result) :map))
      (is (some #(= % [:id [:= 1]]) (rest result)))
      (is (some #(and (= :tags (first %))
                      (= :set (first (last %)))
                      (= {:min 2 :max 2} (second (last %))))
                (rest result)))
      (is (some #(and (= :items (first %))
                      (= :tuple (first (last %))))
                (rest result)))))

  (testing "list"
    (is (= (data->malli '(1 2 3))
           [:tuple [:= 1] [:= 2] [:= 3]])))

  (testing "lazy seq"
    (is (= (data->malli (range 4))
           [:tuple [:= 0] [:= 1] [:= 2] [:= 3]])))

  (testing "uuid and inst"
    (let [uuid-val (UUID/randomUUID)
          instant-val (Date/from (Instant/now))]
      (is (= (data->malli uuid-val) [:= uuid-val]))
      (is (= (data->malli instant-val) [:= instant-val])))))
