(ns schemallic.integration.schemallic.gen.gen-edn-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.gen :as g])
  (:import
   [clojure.lang IObj]))

(deftest gen-edn-metadata-generation-test
  (testing "generated EDN as metadata to existing schemas"
    (doseq [[label schema _malli _type] @models-sample]

      (testing (str "Testing " label)
        (testing "with 0 params (defaults)"
          (let [metadata (g/gen-edn)]
            (is (map? metadata)
                "Generated EDN should be a map")
            (is (every? keyword? (keys metadata))
                "Generated EDN keys should be keywords")
            (when (instance? IObj schema)
              (let [schema-with-meta (with-meta schema metadata)]
                (is (= (meta schema-with-meta) metadata)
                    "Metadata matches generated EDN (0 params)")
                (when (map? schema)
                  (is (= (set (keys schema))
                         (set (keys schema-with-meta)))
                      "Schema keys remain the same (0 params)"))))))

        (testing "with 1 param (num-keys only)"
          (doseq [num-keys (range 0 6)]

            (testing (str "num-keys=" num-keys)
              (let [metadata (g/gen-edn num-keys)]
                (is (map? metadata)
                    (str "Generated EDN should be a map for keys=" num-keys))
                (is (every? keyword? (keys metadata))
                    (str "Generated EDN keys should be keywords for keys=" num-keys))
                (when (pos? num-keys)
                  (is (= num-keys (count metadata))
                      (str "Generated EDN should have " num-keys " keys")))
                (when (instance? IObj schema)
                  (let [schema-with-meta (with-meta schema metadata)]
                    (is (= (meta schema-with-meta) metadata)
                        (str "Metadata matches generated EDN (1 param) keys=" num-keys))
                    (when (map? schema)
                      (is (= (set (keys schema))
                             (set (keys schema-with-meta)))
                          (str "Schema keys remain the same (1 param) keys=" num-keys)))))))))

        (testing "with 2 params (num-keys + depth)"
          (doseq [num-keys (range 0 6)
                  depth (range 0 3)]

            (testing (str "num-keys=" num-keys ", depth=" depth)
              (let [metadata (g/gen-edn num-keys depth)]
                (is (map? metadata)
                    (str "Generated EDN should be a map for keys=" num-keys " depth=" depth))
                (is (every? keyword? (keys metadata))
                    (str "Generated EDN keys should be keywords for keys=" num-keys " depth=" depth))
                (when (pos? num-keys)
                  (is (= num-keys (count metadata))
                      (str "Generated EDN should have " num-keys " keys for depth=" depth)))
                (when (instance? IObj schema)
                  (let [schema-with-meta (with-meta schema metadata)]
                    (is (= (meta schema-with-meta) metadata)
                        (str "Metadata matches generated EDN (2 params) keys=" num-keys " depth=" depth))
                    (when (map? schema)
                      (is (= (set (keys schema))
                             (set (keys schema-with-meta)))
                          (str "Schema keys remain the same (2 params) keys=" num-keys " depth=" depth)))))))))))))
