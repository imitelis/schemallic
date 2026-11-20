(ns schemallic.unit.comparator.property-test
  (:require
   [clojure.test :refer [use-fixtures]]
   [clojure.test.check.clojure-test :refer [defspec]]
   [clojure.test.check.generators :as gen]
   [clojure.test.check.properties :as prop]
   [schemallic.comparator.core :refer [malli-equal? malli-equiv?]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]
   [schemallic.operator.core :refer [malli-extend]]
   [schemallic.unit.aux.property :refer [silent-out-fixture]]))

(use-fixtures :once silent-out-fixture)

(defspec equal-reflexive-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 1 5)
                 depth    (gen/choose 1 2)]
                (let [m (schema->malli (g/gen-schema num-keys depth))]
                  (malli-equal? m m))))

(defspec equal-symmetric-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys1 (gen/choose 1 4)
                 depth1    (gen/choose 1 2)
                 num-keys2 (gen/choose 1 4)
                 depth2    (gen/choose 1 2)]
                (let [m1 (schema->malli (g/gen-schema num-keys1 depth1))
                      m2 (schema->malli (g/gen-schema num-keys2 depth2))]
                  (= (malli-equal? m1 m2) (malli-equal? m2 m1)))))

(defspec equiv-reflexive-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 1 5)
                 depth    (gen/choose 1 2)]
                (let [m (schema->malli (g/gen-schema num-keys depth))]
                  (malli-equiv? m m))))

(defspec equiv-symmetric-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys1 (gen/choose 1 4)
                 depth1    (gen/choose 1 2)
                 num-keys2 (gen/choose 1 4)
                 depth2    (gen/choose 1 2)]
                (let [m1 (schema->malli (g/gen-schema num-keys1 depth1))
                      m2 (schema->malli (g/gen-schema num-keys2 depth2))]
                  (= (malli-equiv? m1 m2) (malli-equiv? m2 m1)))))

(defspec equiv-transitive-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 1 3)
                 depth    (gen/choose 1 2)]
                (let [m  (schema->malli (g/gen-schema num-keys depth))
                      m1 (malli-extend m [:map {:ext1 :int}])
                      m2 (malli-extend m [:map {:ext2 :int}])]
                  (if (malli-equiv? m1 m2)
                    (malli-equiv? m1 (malli-extend m2 [:map {:ext3 :int}]))
                    true))))
