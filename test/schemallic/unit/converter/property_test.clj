(ns schemallic.unit.converter.property-test
  (:require
   [clojure.test :refer [use-fixtures]]
   [clojure.test.check.clojure-test :refer [defspec]]
   [clojure.test.check.generators :as gen]
   [clojure.test.check.properties :as prop]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.core :as s]
   [schemallic.gen :as g]
   [schemallic.transforms.malli :refer [data->malli]]
   [schemallic.unit.aux.property :refer [silent-fixture]]))

(use-fixtures :once silent-fixture)

(defspec t-primitive-types-convert-to-malli {:num-tests 50 :seed 20250101}
  (prop/for-all [prim (gen/elements [s/Int s/Str s/Bool s/Num s/Keyword
                                     s/Symbol s/Uuid s/Any])]
                (some? (schema->malli prim))))

(defspec t-conversion-deterministic {:num-tests 30 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 1 5)
                 depth    (gen/choose 1 2)]
                (let [schema (g/gen-schema num-keys depth)
                      r1     (schema->malli schema)
                      r2     (schema->malli schema)]
                  (= r1 r2))))

(defspec t-data->malli-round-trip {:num-tests 30 :seed 20250101}
  (prop/for-all [n (gen/choose 1 5)]
                (let [data {:id n :name (str "n" n)}
                      malli-sch (data->malli data)
                      gen-data  (g/gen-data malli-sch)]
                  (m/validate malli-sch gen-data))))
