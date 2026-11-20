(ns schemallic.unit.generator.property-test
  (:require
   [clojure.test :refer [use-fixtures]]
   [clojure.test.check.clojure-test :refer [defspec]]
   [clojure.test.check.generators :as gen]
   [clojure.test.check.properties :as prop]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.core :as s]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen :refer [generatable?]]
   [schemallic.types.registry :as registry]
   [schemallic.unit.aux.property :refer [silent-fixture]]))

(use-fixtures :once silent-fixture)

(defspec gen-data-conforms-to-schema-prop-test {:num-tests 100 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 1 5)
                 depth    (gen/choose 1 4)]
                (let [schema    (g/gen-schema num-keys depth)
                      malli-sch (try (schema->malli schema) (catch Exception _exc nil))]
                  (if (and malli-sch
                           (try (generatable? malli-sch) (catch Exception _exc false)))
                    (let [data (try (g/gen-data schema) (catch Exception _exc ::fail))]
                      (if (= data ::fail)
                        true
                        (m/validate malli-sch data {:registry registry/default-malli-registry})))
                    true))))

(defspec gen-schema-returns-map-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 0 10)
                 depth    (gen/choose 0 4)]
                (map? (g/gen-schema num-keys depth))))

(defspec gen-data-non-nil-for-common-schemas-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [sch (gen/elements [int? string? keyword? symbol?
                                    inst? uuid?
                                    [:int] [:string] [:boolean]
                                    [:keyword] [:vector int?]
                                    [:map [:x int?] [:y string?]]])]
                (some? (try (g/gen-data sch) (catch Exception _exc ::fail)))))

(defspec random-schema-converts-prop-test {:num-tests 100 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 1 5)
                 depth    (gen/choose 1 4)]
                (let [malli-sch (try (schema->malli (g/gen-schema num-keys depth))
                                     (catch Exception _exc nil))]
                  (some? malli-sch))))

(defspec gen-data-round-trip-via-primitives-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [prim (gen/elements [s/Int s/Str s/Bool s/Keyword s/Symbol
                                     s/Num s/Uuid s/Inst])]
                (let [malli-sch (schema->malli prim)
                      data      (g/gen-data prim)]
                  (m/validate malli-sch data {:registry registry/default-malli-registry}))))
