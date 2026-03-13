(ns schemallic.unit.internals.def-macro.clopen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.clopen :refer [apply-clopen-flag maybe-apply-clopen
                                                  resolve-closed-flag]]
   [schemallic.unit.internals.aux.def-macro.clopen :refer [make-var]]))

(deftest resolve-closed-flag-test
  (testing "returns provided closed value when present"
    (is (true?  (resolve-closed-flag true)))
    (is (false? (resolve-closed-flag false))))

  (testing "returns nil when closed? not provided"
    (is (nil? (resolve-closed-flag nil)))))

(deftest apply-clopen-flag-test
  (testing "closed and open flags"
    (doseq [[schema flag expected]
            [[[:map {:description "A test map"} [:bar :int]]
              [:closed? true]
              [:map {:description "A test map" :closed true} [:bar :int]]]

             [[:map [:bar :int]]
              [:closed? true]
              [:map {:closed true} [:bar :int]]]

             [[:map {:description "A test map"} [:bar :int]]
              [:closed? false]
              [:map {:description "A test map" :closed false} [:bar :int]]]

             [[:map [:bar :int]]
              [:closed? false]
              [:map {:closed false} [:bar :int]]]]]

      (is (= expected (apply-clopen-flag schema (first flag) (second flag))))))

  (testing "unchanged schemas"
    (doseq [schema [[:map [:bar :int]]
                    [:map {:description "Info"} [:bar :int]]
                    [:vector :int]
                    :some-keyword]]
      (is (= schema (apply-clopen-flag schema))))))

(deftest apply-clopen-flag-edge-cases-test
  (testing "flag precedence"
    (is (= [:map {:closed true} [:a :int]]
           (apply-clopen-flag [:map [:a :int]] :closed? true :open? true))))

  (testing "empty map schema"
    (is (= [:map {:closed true}]
           (apply-clopen-flag [:map] :closed? true))))

  (testing "existing options preserved"
    (let [schema [:map {:description "test"} [:a :int]]]
      (is (= schema (apply-clopen-flag schema)))))

  (testing "existing closed flag overridden"
    (is (= [:map {:closed true} [:a :int]]
           (apply-clopen-flag [:map {:closed false} [:a :int]] :closed? true))))

  (testing "schemas that should remain unchanged"
    (doseq [schema [[:vector [:map [:nested :int]]]
                    "string-schema"
                    42
                    [:not-map :some :data]]]
      (is (= schema (apply-clopen-flag schema :closed? true))))))

(deftest maybe-apply-clopen-test
  (let [closed  (make-var 'ClosedMap [:map {:closed true} [:a :int] [:b :string]])
        open    (make-var 'OpenMap   [:map {:closed false} [:x :int]])
        non-map (make-var 'NonMap    [:vector :int])
        no-meta (make-var 'NoMeta    [:map [:c :int]])]

    (testing "closed map processed"
      (is (= [:map {:closed true} [:a :int] [:b :string]]
             (maybe-apply-clopen closed @closed))))

    (testing "open map processed"
      (is (= [:map {:closed false} [:x :int]]
             (maybe-apply-clopen open @open))))

    (testing "schemas not modified"
      (doseq [[v value] [[non-map @non-map]
                         [no-meta @no-meta]]]
        (is (= value (maybe-apply-clopen v value)))))))

(deftest maybe-apply-clopen-edge-cases-test
  (testing "non-map schemas never processed"
    (doseq [v [(make-var 'VectorVar [:vector :int] {:closed true})
               (make-var 'StringVar 'StringSchema {:closed true})]]
      (is (= @v (maybe-apply-clopen v @v)))))

  (testing "map without metadata unchanged"
    (let [plain (make-var 'PlainMap [:map [:x :int]])]
      (is (= @plain (maybe-apply-clopen plain @plain)))))

  (testing "non-vector schema unchanged"
    (let [weird (make-var 'WeirdMap 'not-a-map {:closed true})]
      (is (= @weird (maybe-apply-clopen weird @weird)))))

  (testing "closed metadata applied"
    (let [v (make-var 'ClosedMapVar [:map {:closed true} [:field :string]])]
      (is (= [:map {:closed true} [:field :string]]
             (maybe-apply-clopen v @v)))))

  (testing "open metadata applied"
    (let [v (make-var 'OpenMapVar [:map {:closed false} [:field :string]])]
      (is (= [:map {:closed false} [:field :string]]
             (maybe-apply-clopen v @v))))))
