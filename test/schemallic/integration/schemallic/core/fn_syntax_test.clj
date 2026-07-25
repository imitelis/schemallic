(ns schemallic.integration.schemallic.core.fn-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest =>-single-arity-schema-form-test
  (testing "s/defn single-arity produces :malli/schema on var"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'add ':- 'schema.core/Int
                  '[x :- schema.core/Int y :- schema.core/Int]
                  '(+ x y)))
      (let [md (meta (resolve 'add))
            malli-schema (:malli/schema md)]
        (is (some? malli-schema) ":malli/schema should be on var")
        (is (vector? malli-schema) "should be a vector")
        (is (= :-> (first malli-schema)) "should start with :->")
        (is (some? (m/schema malli-schema))
            "should be a valid Malli schema")))))

(deftest =>-multi-arity-schema-form-test
  (testing "s/defn multi-arity produces :function schema on var"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'greet ':- 'schema.core/Str
                  '([name :- schema.core/Str]
                    (str "Hello, " name))
                  '([title :- schema.core/Str name :- schema.core/Str]
                    (str "Hello, " title " " name))))
      (let [md (meta (resolve 'greet))
            malli-schema (:malli/schema md)]
        (is (some? malli-schema) ":malli/schema should be on var")
        (is (vector? malli-schema) "should be a vector")
        (is (= :function (first malli-schema)) "should start with :function")
        (is (some? (m/schema malli-schema))
            "should be a valid Malli schema")))))

(deftest =>-single-arity-validates-function-test
  (testing "s/defn single-arity function validates against its :malli/schema"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'multiply ':- 'schema.core/Int
                  '[a :- schema.core/Int b :- schema.core/Int]
                  '(* a b)))
      (let [malli-schema (:malli/schema (meta (resolve 'multiply)))]
        (is (some? malli-schema) "should have :malli/schema")
        (is (true? (m/validate malli-schema @(resolve 'multiply)))
            "function should pass validation")))))

(deftest =>-multi-arity-validates-function-test
  (testing "s/defn multi-arity function validates against its :malli/schema"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'format-name ':- 'schema.core/Str
                  '([first-name :- schema.core/Str]
                    first-name)
                  '([first-name :- schema.core/Str last-name :- schema.core/Str]
                    (str first-name " " last-name))))
      (let [malli-schema (:malli/schema (meta (resolve 'format-name)))]
        (is (some? malli-schema) "should have :malli/schema")
        (is (true? (m/validate malli-schema @(resolve 'format-name)))
            "function should pass validation")))))

(deftest =>-single-arity-schema-content-test
  (testing "s/defn single-arity :schema is a single FnSchema"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'add2 ':- 'schema.core/Int
                  '[x :- schema.core/Int y :- schema.core/Int]
                  '(+ x y)))
      (let [md (meta (resolve 'add2))
            schema-val (:schema md)]
        (is (some? schema-val) ":schema should be present")
        (is (not (vector? schema-val)) ":schema should not be a vector for single-arity")
        (is (= "schema.core.FnSchema" (.getName (class schema-val)))
            ":schema should be a FnSchema")))))

(deftest =>-multi-arity-schema-content-test
  (testing "s/defn multi-arity :schema is a vector of FnSchemas"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'greet2 ':- 'schema.core/Str
                  '([name :- schema.core/Str]
                    (str "Hello, " name))
                  '([title :- schema.core/Str name :- schema.core/Str]
                    (str "Hello, " title " " name))))
      (let [md (meta (resolve 'greet2))
            schema-val (:schema md)]
        (is (vector? schema-val) ":schema should be a vector for multi-arity")
        (is (= 2 (count schema-val)) ":schema vector should have one entry per arity")
        (is (every? #(= "schema.core.FnSchema" (.getName (class %))) schema-val)
            "every entry should be a FnSchema")))))

(deftest =>-schema-on-both-var-and-fn-test
  (testing ":schema is present on both var and fn object"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'multiply2 ':- 'schema.core/Int
                  '[a :- schema.core/Int b :- schema.core/Int]
                  '(* a b)))
      (let [var-md (meta (resolve 'multiply2))
            fn-md (meta @(resolve 'multiply2))]
        (is (some? (:schema var-md)) ":schema should be on var")
        (is (some? (:schema fn-md)) ":schema should be on fn object")
        (is (= (:schema var-md) (:schema fn-md))
            "var and fn object :schema should be equal")))))

(deftest destruct-map-keys-validates-test
  (testing "map destructuring with :keys validates and destructures correctly"
    (with-temp-ns
      (eval '(schemallic.core/defn greet-user :- schema.core/Str
               [{:keys [name age]} :- {:id schema.core/Int :name schema.core/Str :age schema.core/Int}]
               (str "Hello " name ", age " age)))
      (is (= "Hello Alice, age 30"
             ((resolve 'greet-user) {:id 1 :name "Alice" :age 30})))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'greet-user) "not-a-map"))))))

(deftest destruct-map-mixed-with-simple-test
  (testing "mixed destructured + simple args validate correctly"
    (with-temp-ns
      (eval '(schemallic.core/defn format-user :- schema.core/Str
               [{:keys [id name]} :- {:id schema.core/Int :name schema.core/Str}
                prefix :- schema.core/Str]
               (str prefix " #" id " " name)))
      (is (= "User #1 Alice"
             ((resolve 'format-user) {:id 1 :name "Alice"} "User")))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'format-user) {:id 1 :name "Alice"} 42))))))

(deftest destruct-map-just-as-test
  (testing ":as destructuring works (no :keys)"
    (with-temp-ns
      (eval '(schemallic.core/defn user-info :- schema.core/Str
               [{:as user} :- {:name schema.core/Str :age schema.core/Int}]
               (str (:name user) " is " (:age user))))
      (is (= "Bob is 25"
             ((resolve 'user-info) {:name "Bob" :age 25}))))))

(deftest destruct-vector-sum-test
  (testing "vector destructuring validates and destructures"
    (with-temp-ns
      (eval '(schemallic.core/defn sum-coords :- schema.core/Int
               [[x y z] :- [schema.core/Int schema.core/Int schema.core/Int]]
               (+ x y z)))
      (is (= 6 ((resolve 'sum-coords) [1 2 3])))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'sum-coords) [1 "bad" 3])))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'sum-coords) [1 2]))))))

(deftest destruct-vector-mixed-with-simple-test
  (testing "vector destructuring mixed with simple args"
    (with-temp-ns
      (eval '(schemallic.core/defn format-coord :- schema.core/Str
               [[x y] :- [schema.core/Int schema.core/Int]
                label :- schema.core/Str]
               (str label ": (" x ", " y ")")))
      (is (= "Point: (3, 4)"
             ((resolve 'format-coord) [3 4] "Point"))))))

(deftest destruct-multi-arity-test
  (testing "multi-arity function with destructured args"
    (with-temp-ns
      (eval '(schemallic.core/defn describe-animal :- schema.core/Str
               ([{:keys [type name]} :- {:type schema.core/Keyword :name schema.core/Str}]
                (str type " " name))
               ([{:keys [type name age]} :- {:type schema.core/Keyword :name schema.core/Str :age schema.core/Int}
                 detail :- schema.core/Bool]
                (if detail
                  (str type " " name " (age: " age ")")
                  (str type " " name)))))
      (is (= ":dog Rex" ((resolve 'describe-animal) {:type :dog :name "Rex"})))
      (is (= ":cat Whiskers (age: 5)"
             ((resolve 'describe-animal) {:type :cat :name "Whiskers" :age 5} true)))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'describe-animal) {:type :cat :name "Whiskers" :age "not-int"} true))))))

(deftest destruct-no-destr-simple-test
  (testing "simple args without destructuring still work correctly"
    (with-temp-ns
      (eval '(schemallic.core/defn add-two :- schema.core/Int
               [x :- schema.core/Int y :- schema.core/Int]
               (+ x y)))
      (is (= 7 ((resolve 'add-two) 3 4)))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'add-two) 3 "not-int")))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'add-two) "not-int" 4))))))

(deftest destruct-malli-schema-form-test
  (testing "defn with destructured args produces correct :malli/schema"
    (with-temp-ns
      (eval '(schemallic.core/defn process-data :- schema.core/Str
               [{:keys [x y]} :- {:x schema.core/Int :y schema.core/Int}
                label :- schema.core/Str]
               (str label ": " x "+" y)))
      (let [md (meta (resolve 'process-data))
            malli-schema (:malli/schema md)]
        (is (some? malli-schema) ":malli/schema should be on var")
        (is (vector? malli-schema) "should be a vector")
        (is (= :-> (first malli-schema)) "should start with :->")
        (is (some? (m/schema malli-schema))
            "should be a valid Malli schema")))))

(deftest destruct-rest-map-test
  (testing "rest arg with map destructuring and schema"
    (with-temp-ns
      (eval '(schemallic.core/defn greet-with-opts :- schema.core/Str
               [name :- schema.core/Str & {:keys [age city] :as opts} :- {schema.core/Keyword schema.core/Any}]
               (str name " age=" age " city=" city)))
      (is (= "Alice age=30 city=NYC"
             ((resolve 'greet-with-opts) "Alice" :age 30 :city "NYC")))
      (is (= "Bob age= city="
             ((resolve 'greet-with-opts) "Bob"))))))

(deftest destruct-rest-vector-test
  (testing "rest arg with vector destructuring and schema"
    (with-temp-ns
      (eval '(schemallic.core/defn sum-rest :- schema.core/Int
               [x :- schema.core/Int y :- schema.core/Int & [z w] :- [schema.core/Int schema.core/Int]]
               (+ x y (or z 0) (or w 0))))
      (is (= 10 ((resolve 'sum-rest) 1 2 3 4)))
      (is (= 3 ((resolve 'sum-rest) 1 2))))))

(deftest destruct-rest-mixed-test
  (testing "simple args + destructured arg + rest with destructuring"
    (with-temp-ns
      (eval '(schemallic.core/defn format-label :- schema.core/Str
               [prefix :- schema.core/Str {:keys [label]} :- {:label schema.core/Str} & {:keys [color size] :as style} :- {schema.core/Keyword schema.core/Any}]
               (str prefix " " label " " color " " size)))
      (is (= "ITEM Widget red large"
             ((resolve 'format-label) "ITEM" {:label "Widget"} :color "red" :size "large"))))))

(deftest destruct-nested-map-test
  (testing "nested map destructuring with validation"
    (with-temp-ns
      (eval '(schemallic.core/defn person-address :- schema.core/Str
               [{:keys [name] {:keys [street city]} :address} :- {:name schema.core/Str :address {:street schema.core/Str :city schema.core/Str}}]
               (str name " lives at " street ", " city)))
      (is (= "Alice lives at 123 Main, NYC"
             ((resolve 'person-address) {:name "Alice" :address {:street "123 Main" :city "NYC"}})))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'person-address) {:name 123 :address {:street 456 :city 789}}))))))

(deftest destruct-nested-vector-test
  (testing "nested vector destructuring with validation"
    (with-temp-ns
      (eval '(schemallic.core/defn sum-nested :- schema.core/Int
               [[x [y z]] :- [schema.core/Int [schema.core/Int schema.core/Int]]]
               (+ x y z)))
      (is (= 6 ((resolve 'sum-nested) [1 [2 3]])))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'sum-nested) ["a" ["b" "c"]]))))))

(deftest destruct-nested-mixed-test
  (testing "mixed nested destructuring: map with nested vector"
    (with-temp-ns
      (eval '(schemallic.core/defn locate-person :- schema.core/Str
               [{:keys [name] [x y] :coords} :- {:name schema.core/Str :coords [schema.core/Int schema.core/Int]}]
               (str name " at (" x "," y ")")))
      (is (= "Alice at (10,20)"
             ((resolve 'locate-person) {:name "Alice" :coords [10 20]})))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'locate-person) {:name 123 :coords ["a" "b"]}))
           "should reject invalid types"))))

(deftest destruct-nested-deep-map-test
  (testing "3-level deep map destructuring with validation"
    (with-temp-ns
      (eval '(schemallic.core/defn deep-person :- schema.core/Str
               [{:keys [a] {:keys [b] {:keys [c]} :inner} :outer}
                :- {:a schema.core/Str :outer {:b schema.core/Str :inner {:c schema.core/Str}}}]
               (str a b c)))
      (is (= "ABC" ((resolve 'deep-person) {:a "A" :outer {:b "B" :inner {:c "C"}}})))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'deep-person) {:a 1 :outer {:b 2 :inner {:c 3}}}))))))

(deftest destruct-nested-deep-vector-test
  (testing "2-level deep vector destructuring with validation"
    (with-temp-ns
      (eval '(schemallic.core/defn deep-sum :- schema.core/Int
               [[[x y] z] :- [[schema.core/Int schema.core/Int] schema.core/Int]]
               (+ x y z)))
      (is (= 6 ((resolve 'deep-sum) [[1 2] 3])))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                            ((resolve 'deep-sum) [["a" "b"] "c"]))))))

(deftest destruct-nested-deep-mixed-test
  (testing "deep mixed: map containing vector containing map"
    (with-temp-ns
      (eval '(schemallic.core/defn deep-mixed-addr :- schema.core/Str
               [{:keys [user] [{:keys [street city]}] :addresses}
                :- {:user schema.core/Str :addresses [{:street schema.core/Str :city schema.core/Str}]}]
               (str user " lives at " street ", " city)))
      (is (= "Bob lives at Main, NYC"
             ((resolve 'deep-mixed-addr) {:user "Bob" :addresses [{:street "Main" :city "NYC"}]})))
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Argument validation failed"
                             ((resolve 'deep-mixed-addr) {:user 123 :addresses [{:street 456 :city 789}]}))))))
