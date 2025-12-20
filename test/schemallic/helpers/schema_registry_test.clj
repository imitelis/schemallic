(ns schemallic.helpers.schema-registry-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.helpers.schema-registry :refer [get-schema store-schema]]))

(deftest store-schema-test
  (testing "Stores and returns a simple schema"
    (reset! @(ns-resolve 'schemallic.helpers.schema-registry 'inner-registry) {})
    (let [schema {:a int?}
          result (store-schema 'Simple schema)]
      (is (m/validate result {:a 42}))
      (is (= result (get-schema 'Simple)))))

  (testing "Resolves references to other schemas"
    (reset! @(ns-resolve 'schemallic.helpers.schema-registry 'inner-registry) {})
    (store-schema 'Base {:x int?})
    (let [schema {:y 'Base}
          result (store-schema 'Derived schema)]
      (is (some? (get-schema 'Derived)))
      (is (m/validate result {:y {:x 10}}))
      (is (= result (get-schema 'Derived))))))
