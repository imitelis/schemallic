(ns schemallic.helpers.schema-meta-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.schema-meta :refer [attach-meta]]))

(deftest attach-meta-test
  (testing "Attaches schema metadata to result and merges into Var metadata"
    (let [v (intern *ns* (gensym "result-var"))
          schema (with-meta [:map [:a :int]] {:closed true})
          result [:processed]
          out (attach-meta v schema result)]

      (is (= out result))
      (is (= (meta out) {:closed true}))
      (is (= (select-keys (meta v) [:closed])
             {:closed true}))))

  (testing "Does nothing when schema has no metadata"
    (let [v (intern *ns* (gensym "result-var"))
          schema [:map [:a :int]]
          result [:processed]
          original-var-meta (meta v)
          out (attach-meta v schema result)]

      (is (= out result))
      (is (nil? (meta out)))
      (is (= (meta v) original-var-meta))))

  (testing "Merges schema metadata into existing Var metadata"
    (let [v (intern *ns* (gensym "result-var"))
          _ (alter-meta! v merge {:existing true})
          schema (with-meta [:map [:a :int]] {:closed true})
          result [:processed]
          out (attach-meta v schema result)]

      (is (= (meta out) {:closed true}))
      (is (= (select-keys (meta v) [:existing :closed])
             {:existing true
              :closed   true})))))
