(ns schemallic.integration.schemallic.gen.gen-property-test
  (:require
   [clojure.test :refer [use-fixtures]]
   [clojure.test.check.clojure-test :refer [defspec]]
   [clojure.test.check.generators :as gen]
   [clojure.test.check.properties :as prop]
   [schemallic.core :as s]
   [schemallic.gen :as g]
   [schemallic.malli :as m]
   [schemallic.unit.aux.property :refer [silent-fixture]]))

(use-fixtures :once silent-fixture)

(defspec gen-schema-shape-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 0 5)
                 depth    (gen/choose 0 3)]
                (map? (g/gen-schema num-keys depth))))

(defspec gen-edn-keyword-keys-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 0 5)
                 depth    (gen/choose 0 3)]
                (let [edn (g/gen-edn num-keys depth)]
                  (and (map? edn)
                       (every? keyword? (keys edn))))))

(defspec gen-data-conforms-to-fixed-schema-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [schema (gen/elements [s/Int
                                       s/Str
                                       s/Bool
                                       s/Keyword
                                       s/Num
                                       s/Uuid
                                       s/Inst
                                       [s/Int]
                                       {:id s/Int :name s/Str}])]
                (let [data (g/gen-data schema)]
                  (m/validate schema data))))
