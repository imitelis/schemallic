(ns schemallic.helpers.schema-clopen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.schema-clopen :refer [apply-clopen-flag maybe-apply-clopen]]))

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


