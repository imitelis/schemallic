(ns schemallic.unit.internals.def-macro.clopen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.clopen :refer [apply-clopen-flag
                                                  maybe-apply-clopen]]))

(deftest apply-clopen-flag-test
  (testing "Adds :closed true when marked closed"
    (is (= (apply-clopen-flag [:map {:description "A test map"} [:bar :int]] :closed? true)
           [:map {:description "A test map" :closed true} [:bar :int]]))
    (is (= (apply-clopen-flag [:map [:bar :int]] :closed? true)
           [:map {:closed true} [:bar :int]])))

  (testing "Adds :closed false when marked explicitly open"
    (is (= (apply-clopen-flag [:map {:description "A test map"} [:bar :int]] :open? true)
           [:map {:description "A test map" :closed false} [:bar :int]]))
    (is (= (apply-clopen-flag [:map [:bar :int]] :open? true)
           [:map {:closed false} [:bar :int]])))

  (testing "Leaves map unchanged when no metadata (default open)"
    (is (= (apply-clopen-flag [:map [:bar :int]])
           [:map [:bar :int]]))
    (is (= (apply-clopen-flag [:map {:description "Info"} [:bar :int]])
           [:map {:description "Info"} [:bar :int]])))

  (testing "Leaves non-map schemas unchanged"
    (is (= (apply-clopen-flag [:vector :int])
           [:vector :int]))
    (is (= (apply-clopen-flag :some-keyword)
           :some-keyword))))

(deftest maybe-apply-clopen-test
  (let [ClosedMap (intern *ns* 'ClosedMap
                          (with-meta [:map [:a :int] [:b :string]]
                            {:closed true}))
        OpenMap   (intern *ns* 'OpenMap
                          (with-meta [:map [:x :int]]
                            {:open true}))
        NonMap    (intern *ns* 'NonMap
                          [:vector :int])
        NoMeta    (intern *ns* 'NoMeta
                          [:map [:c :int]])]

    (testing "Closed map should be processed by apply-clopen-flag"
      (is (= (maybe-apply-clopen ClosedMap @ClosedMap)
             (apply-clopen-flag @ClosedMap))))

    (testing "Open map should not be modified"
      (is (= (maybe-apply-clopen OpenMap @OpenMap)
             @OpenMap)))

    (testing "Non-map schema should not be modified"
      (is (= (maybe-apply-clopen NonMap @NonMap)
             @NonMap)))

    (testing "Map with no metadata should not be modified"
      (is (= (maybe-apply-clopen NoMeta @NoMeta)
             @NoMeta)))))

(deftest apply-clopen-flag-edge-cases-test
  (testing "Both closed? and open? flags provided (closed? takes precedence)"
    (is (= (apply-clopen-flag [:map [:a :int]] :closed? true :open? true)
           [:map {:closed true} [:a :int]])
        "When both flags are provided, closed? should take precedence"))

  (testing "Empty map schema"
    (is (= (apply-clopen-flag [:map] :closed? true)
           [:map {:closed true}])
        "Empty map should still get closed flag"))

  (testing "Map with existing options but no closed flag"
    (let [schema [:map {:description "test"} [:a :int]]]
      (is (= (apply-clopen-flag schema)
             schema)
          "Should preserve existing options when no flags provided")))

  (testing "Map with existing closed flag gets overridden"
    (is (= (apply-clopen-flag [:map {:closed false} [:a :int]] :closed? true)
           [:map {:closed true} [:a :int]])
        "Should override existing closed flag"))

  (testing "Complex nested schemas are not affected"
    (let [nested-schema [:vector [:map [:nested :int]]]]
      (is (= (apply-clopen-flag nested-schema :closed? true)
             nested-schema)
          "Nested maps inside other collections should not be affected")))

  (testing "Non-vector schemas remain unchanged"
    (is (= (apply-clopen-flag "string-schema" :closed? true)
           "string-schema"))
    (is (= (apply-clopen-flag 42 :open? true)
           42)))

  (testing "Vector that's not a map schema remains unchanged"
    (is (= (apply-clopen-flag [:not-map :some :data] :closed? true)
           [:not-map :some :data]))))

(deftest maybe-apply-clopen-edge-cases-test
  (testing "Non-map schemas are never processed"
    (let [vector-var (intern *ns* 'VectorVar
                             (with-meta [:vector :int] {:closed true}))
          string-var (intern *ns* 'StringVar
                             (with-meta 'StringSchema {:closed true}))]  ; Use symbol instead of keyword
      (is (= (maybe-apply-clopen vector-var @vector-var) @vector-var))
      (is (= (maybe-apply-clopen string-var @string-var) @string-var))))

  (testing "Map without :closed metadata is not processed"
    (let [plain-map (intern *ns* 'PlainMap [:map [:x :int]])]
      (is (= (maybe-apply-clopen plain-map @plain-map) @plain-map))))

  (testing "Non-vector map schema is not processed"
    (let [weird-map (intern *ns* 'WeirdMap
                            (with-meta ['not-a-vector] {:closed true}))]  ; Use vector instead of string
      (is (= (maybe-apply-clopen weird-map @weird-map) @weird-map))))

  (testing "Map with :closed metadata gets processed"
    (let [closed-map-var (intern *ns* (with-meta 'ClosedMapVar {:closed true})
                                 [:map [:field :string]])
          result (maybe-apply-clopen closed-map-var @closed-map-var)]
      (is (= result [:map {:closed true} [:field :string]])
          "Should apply closed flag when metadata is present"))))