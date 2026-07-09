(ns schemallic.unit.comparator.property-test
  (:require
   [clojure.test :refer [use-fixtures]]
   [clojure.test.check.clojure-test :refer [defspec]]
   [clojure.test.check.generators :as gen]
   [clojure.test.check.properties :as prop]
   [schemallic.comparator.core :refer [malli-equal? malli-equiv?]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]
   [schemallic.unit.aux.property :refer [silent-out-fixture]]))

(use-fixtures :once silent-out-fixture)

(defspec t-equal-reflexive 50
  (prop/for-all [num-keys (gen/choose 1 5)
                 depth    (gen/choose 1 2)]
                (let [m (schema->malli (g/gen-schema num-keys depth))]
                  (malli-equal? m m))))

(defspec t-equal-symmetric 50
  (prop/for-all [num-keys1 (gen/choose 1 4)
                 depth1    (gen/choose 1 2)
                 num-keys2 (gen/choose 1 4)
                 depth2    (gen/choose 1 2)]
                (let [m1 (schema->malli (g/gen-schema num-keys1 depth1))
                      m2 (schema->malli (g/gen-schema num-keys2 depth2))]
                  (= (malli-equal? m1 m2) (malli-equal? m2 m1)))))

(defspec t-equiv-reflexive 50
  (prop/for-all [num-keys (gen/choose 1 5)
                 depth    (gen/choose 1 2)]
                (let [m (schema->malli (g/gen-schema num-keys depth))]
                  (malli-equiv? m m))))
