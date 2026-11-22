(ns schemallic.unit.operator.property-test
  (:require
   [clojure.test :refer [use-fixtures]]
   [clojure.test.check.clojure-test :refer [defspec]]
   [clojure.test.check.generators :as gen]
   [clojure.test.check.properties :as prop]
   [malli.core :as m]
   [schemallic.comparator.core :refer [malli-equal?]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]
   [schemallic.operator.core :refer [malli-extend malli-info
                                     malli-intersect malli-merge
                                     malli-patch]]
   [schemallic.types.registry :as registry]
   [schemallic.unit.aux.property :refer [silent-fixture]]))

(use-fixtures :once silent-fixture)

(def map-schema-gen
  (gen/such-that (fn [m] (= :map (first m)))
                 (gen/fmap #(schema->malli (g/gen-schema (first %) (second %)))
                           (gen/tuple (gen/choose 1 4) (gen/choose 1 2)))))

(defspec extend-identity-on-empty-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m map-schema-gen]
                (malli-equal? (malli-extend m [:map]) m)))

(defspec extend-preserves-original-keys-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m map-schema-gen
                 ext map-schema-gen]
                (let [result  (malli-extend m ext)
                      m-keys  (set (map first (filter vector? (rest m))))
                      r-keys  (set (map first (filter vector? (rest result))))]
                  (every? #(contains? r-keys %) m-keys))))

(defspec merge-preserves-all-keys-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m1 map-schema-gen
                 m2 map-schema-gen]
                (let [merged (try (m/form (malli-merge m1 m2) {:registry registry/default-malli-registry})
                                  (catch Exception _exc ::invalid))]
                  (if (= ::invalid merged)
                    true
                    (let [r-keys  (set (map first (filter vector? (rest merged))))
                          m1-keys (set (map first (filter vector? (rest m1))))
                          m2-keys (set (map first (filter vector? (rest m2))))]
                      (every? #(contains? r-keys %) (into m1-keys m2-keys)))))))

(defspec extend-first-wins-on-conflict-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m map-schema-gen]
                (let [entries (filter vector? (rest m))]
                  (if (seq entries)
                    (let [[k]    (first entries)
                          m2     [:map [k :boolean]]
                          result (malli-extend m m2)]
                      (= (some #(when (= (first %) k) %) (rest m))
                         (some #(when (= (first %) k) %) (rest result))))
                    true))))

(defspec intersect-reflexive-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m map-schema-gen]
                (malli-equal? (malli-intersect m m) m)))

(defspec intersect-keys-are-subset-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m1 map-schema-gen
                 m2 map-schema-gen]
                (let [result  (malli-intersect m1 m2)
                      r-keys  (set (map first (filter vector? (rest result))))
                      m1-keys (set (map first (filter vector? (rest m1))))
                      m2-keys (set (map first (filter vector? (rest m2))))]
                  (every? #(and (contains? m1-keys %) (contains? m2-keys %)) r-keys))))

(defspec patch-adds-keys-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [base map-schema-gen
                 ext map-schema-gen]
                (let [result (malli-patch base ext)
                      r-keys (set (map first (filter vector? (rest result))))
                      b-keys (set (map first (filter vector? (rest base))))]
                  (every? #(contains? r-keys %) b-keys))))

(defspec info-returns-map-with-expected-keys-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [num-keys (gen/choose 1 4)
                 depth    (gen/choose 1 2)]
                (let [m    (schema->malli (g/gen-schema num-keys depth))
                      info (malli-info m)]
                  (and (map? info)
                       (contains? info :schema)
                       (contains? info :structure)
                       (contains? info :keys)
                       (contains? info :types)
                       (contains? info :behavior)))))

(defspec info-schema-section-is-map-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m map-schema-gen]
                (let [info (malli-info m)]
                  (map? (:schema info)))))

;; Pipeline tests: extend -> merge -> patch

(defspec pipeline-extend-then-merge-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m1 map-schema-gen
                 m2 map-schema-gen]
                (let [extended (malli-extend m1 m2)
                      merged   (malli-merge extended m2)
                      m-form   (m/form merged {:registry registry/default-malli-registry})
                      r-keys   (set (map first (filter vector? (rest m-form))))
                      m1-keys  (set (map first (filter vector? (rest m1))))]
                  (every? #(contains? r-keys %) m1-keys))))

(defspec pipeline-extend-then-patch-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [base map-schema-gen
                 ext  map-schema-gen]
                (let [extended (malli-extend base ext)
                      patched  (malli-patch extended ext)
                      e-keys   (set (map first (filter vector? (rest (m/form extended {:registry registry/default-malli-registry})))))]
                  (every? #(contains? (set (map first (filter vector? (rest (m/form patched {:registry registry/default-malli-registry}))))) %) e-keys))))

(defspec pipeline-merge-then-patch-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m1 map-schema-gen
                 m2 map-schema-gen]
                (let [merged  (malli-merge m1 m2)
                      patched (malli-patch merged m2)
                      p-form  (m/form patched {:registry registry/default-malli-registry})]
                  (and (vector? p-form)
                       (= :map (first p-form))))))

(defspec pipeline-full-prop-test {:num-tests 50 :seed 20250101}
  (prop/for-all [m1 map-schema-gen
                 m2 map-schema-gen
                 m3 map-schema-gen]
                (let [result (-> m1
                                 (malli-extend m2)
                                 (malli-merge m3)
                                 (malli-patch m2))]
                  (and (vector? (m/form result {:registry registry/default-malli-registry}))
                       (= :map (first (m/form result {:registry registry/default-malli-registry})))))))
