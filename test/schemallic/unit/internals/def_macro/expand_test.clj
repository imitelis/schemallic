(ns schemallic.unit.internals.def-macro.expand-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.expand :refer [extract-entry-metadata]]))

(deftest extract-entry-metadata-preserves-containers
  (testing "map values with metadata keep their own meta"
    (let [nested (with-meta {:x 'int} {:closed true})
          form (with-meta {:nested nested} {:doc "root"})
          result (extract-entry-metadata form)]
      (is (= (meta (get result :nested)) {:closed true}))
      (is (= (get result :nested) nested))))

  (testing "set values with metadata are consumed as entry-meta like vectors"
    (let [nested (with-meta #{'keyword} {:description "tags"})
          form (with-meta {:tags nested} {})
          result (extract-entry-metadata form)]
      (is (= {:tags {:description "tags"}} (:schemallic/entry-meta (meta result))))
      (is (nil? (meta (get result :tags))))
      (is (= #{'keyword} (get result :tags))))))

(deftest extract-entry-metadata-extracts-non-containers
  (testing "extracts ^{} from symbol entry and stores in :schemallic/entry-meta"
    (let [v (with-meta 's/Int {:min 18})
          form (with-meta {:age v} {})
          result (extract-entry-metadata form)
          entry-meta (:schemallic/entry-meta (meta result))]
      (is (= {:age {:min 18}} entry-meta))
      (is (nil? (meta (get result :age))))))

  (testing "multiple entries with ^{} all captured"
    (let [age (with-meta 's/Int {:min 18})
          s-name (with-meta 's/Str {:min 1 :max 50})
          form (with-meta {:age age :name s-name} {})
          result (extract-entry-metadata form)
          entry-meta (:schemallic/entry-meta (meta result))]
      (is (= {:age {:min 18} :name {:min 1 :max 50}} entry-meta))
      (is (nil? (meta (get result :age))))
      (is (nil? (meta (get result :name))))))

  (testing "entry without metadata leaves no entry-meta"
    (let [form (with-meta {:age 's/Int} {:closed true})
          result (extract-entry-metadata form)]
      (is (nil? (:schemallic/entry-meta (meta result))))
      (is (= (meta result) {:closed true})))))

(deftest extract-entry-metadata-merges-with-existing
  (testing "merges new entry-meta with existing map metadata"
    (let [v (with-meta 's/Str {:required true})
          form (with-meta {:name v} {:closed true})
          result (extract-entry-metadata form)
          result-meta (meta result)]
      (is (= {:closed true} (select-keys result-meta [:closed])))
      (is (= {:name {:required true}} (:schemallic/entry-meta result-meta))))))

(deftest extract-entry-metadata-non-map
  (testing "non-map input returned unchanged"
    (is (= [1 2 3] (extract-entry-metadata [1 2 3])))
    (is (= 's/Int (extract-entry-metadata 's/Int)))
    (is (= "hello" (extract-entry-metadata "hello")))))

(deftest extract-entry-metadata-mixed
  (testing "containers preserved, symbols extracted in same map"
    (let [nested (with-meta {:bio 'string} {:closed true})
          age (with-meta 's/Int {:min 18})
          form (with-meta {:profile nested :age age} {})
          result (extract-entry-metadata form)
          entry-meta (:schemallic/entry-meta (meta result))]
      (is (= {:profile nested} (select-keys result [:profile])))
      (is (= {:age {:min 18}} entry-meta))
      (is (nil? (meta (get result :age))))
      (is (= (meta (get result :profile)) {:closed true})))))
