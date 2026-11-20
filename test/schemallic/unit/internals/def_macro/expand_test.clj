(ns schemallic.unit.internals.def-macro.expand-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.expand :refer [extract-entry-metadata
                                                  regular-def-expansion
                                                  schema-def-expansion
                                                  validated-var-expansion]]))

(deftest validated-var-expansion-test
  (testing "wraps a validated def in let with malli validation"
    (let [form (validated-var-expansion 'MyName 'int 42)
          subforms (filter seq? (tree-seq coll? seq form))]
      (is (= 'clojure.core/let (first form)))
      (is (some #(= (list 'schemallic.error.core/raise :def-macro/value-validation)
                    (take 2 %))
                subforms))
      (is (some #(= '(def MyName 42) (take 3 %)) subforms)))))

(deftest validated-var-expansion-docstring-test
  (testing "emits the docstring in the def form"
    (let [form (validated-var-expansion 'MyName 'int "doc" 42)
          subforms (filter seq? (tree-seq coll? seq form))]
      (is (some #(= '(def MyName "doc" 42) (take 4 %)) subforms)))))

(deftest extract-entry-metadata-preserves-containers-test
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

(deftest extract-entry-metadata-extracts-non-containers-test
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

(deftest extract-entry-metadata-merges-with-existing-test
  (testing "merges new entry-meta with existing map metadata"
    (let [v (with-meta 's/Str {:required true})
          form (with-meta {:name v} {:closed true})
          result (extract-entry-metadata form)
          result-meta (meta result)]
      (is (= {:closed true} (select-keys result-meta [:closed])))
      (is (= {:name {:required true}} (:schemallic/entry-meta result-meta))))))

(deftest extract-entry-metadata-non-map-test
  (testing "non-map input returned unchanged"
    (is (= [1 2 3] (extract-entry-metadata [1 2 3])))
    (is (= 's/Int (extract-entry-metadata 's/Int)))
    (is (= "hello" (extract-entry-metadata "hello")))))

(deftest extract-entry-metadata-element-meta-test
  (testing "leaf elements with ^{} are captured positionally on the container"
    (let [v (with-meta 's/Int {:gt 0})
          form (with-meta {:lines [v]} {})
          result (extract-entry-metadata form)
          em (:schemallic/element-meta (meta (get result :lines)))]
      (is (= [{:gt 0}] em))
      (is (= ['s/Int] (vec (get result :lines))))
      (is (nil? (meta (first (get result :lines))))))))

(deftest extract-entry-metadata-element-alignment-test
  (testing "map elements keep their own metadata and no element-meta carrier"
    (let [sku (with-meta 's/Str {:upper-case true})
          element (with-meta {:sku sku} {})
          form (with-meta {:items [element]} {})
          result (extract-entry-metadata form)]
      (is (nil? (:schemallic/element-meta (meta (get result :items)))))
      (is (some? (:schemallic/entry-meta (meta (first (get result :items))))))))

  (testing "mixed elements keep index alignment"
    (let [a (with-meta {:x 's/Int} {})
          b (with-meta 's/Int {:gt 5})
          form (with-meta {:xs [a b]} {})
          result (extract-entry-metadata form)
          em (:schemallic/element-meta (meta (get result :xs)))]
      (is (= [nil {:gt 5}] em)))))

(deftest extract-entry-metadata-element-set-test
  (testing "sets capture element metadata"
    (let [v (with-meta 's/Int {:min 1})
          form (with-meta {:vals #{v}} {})
          result (extract-entry-metadata form)
          em (:schemallic/element-meta (meta (get result :vals)))]
      (is (= [{:min 1}] em))))

  (testing "no metadata leaves no :schemallic/element-meta"
    (let [form (with-meta {:nums ['s/Int]} {})
          result (extract-entry-metadata form)]
      (is (nil? (:schemallic/element-meta (meta (get result :nums)))))
      (is (nil? (meta (get result :nums)))))))

(deftest extract-entry-metadata-mixed-test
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

(deftest schema-def-expansion-test
  (testing "binds the schema, defs it, then registers the converted form"
    (let [form (schema-def-expansion 'User {:id 'int})
          subforms (filter seq? (tree-seq coll? seq form))]
      (is (= 'clojure.core/let (first form)))
      (is (some #(= (list 'schemallic.internals.def-macro.protocol/store-schema
                          '(quote User))
                    (take 2 %))
                subforms))
      (is (some #(= 'schemallic.internals.def-macro.meta/apply-meta (first %)) subforms))
      (is (some #(and (= 'clojure.core/alter-meta! (first %))
                      (= '(var User) (second %)))
                subforms)))))

(deftest schema-def-expansion-docstring-test
  (testing "reflects a docstring into the schema metadata"
    (let [form (schema-def-expansion 'User "doc" {:id 'int})
          subforms (filter seq? (tree-seq coll? seq form))]
      (is (some #(= (list 'clojure.core/vary-meta {:id 'int} 'clojure.core/assoc
                          :doc "doc")
                    (take 5 %))
                subforms)))))

(deftest schema-def-expansion-non-iobj-schema-test
  (testing "non-IObj schemas are quoted without stripping metadata"
    (let [form (schema-def-expansion 'Age :int)
          subforms (filter seq? (tree-seq coll? seq form))]
      (is (= 'clojure.core/let (first form)))
      (is (some #(= '(quote :int) %) subforms))
      (is (some #(= (list 'schemallic.internals.def-macro.protocol/store-schema
                          '(quote Age))
                    (take 2 %))
                subforms)))))

(deftest schema-def-expansion-docstring-strips-orig-doc-test
  (testing "an explicit docstring removes :doc from the quoted original form"
    (let [schema (with-meta {:id 'int} {:doc "old doc"})
          form (schema-def-expansion 'User "new doc" schema)
          subforms (filter seq? (tree-seq coll? seq form))]
      (is (some #(= '(quote {:id int}) %) subforms))
      (is (some #(= (list 'clojure.core/vary-meta {:id 'int} 'clojure.core/assoc
                          :doc "new doc")
                    (take 5 %))
                subforms))
      (is (some #(= (list 'schemallic.internals.def-macro.protocol/store-schema
                          '(quote User))
                    (take 2 %))
                subforms)))))

(deftest regular-def-expansion-test
  (testing "emits a plain def"
    (is (= '(def X 42) (regular-def-expansion 'X 42)))))

(deftest regular-def-expansion-docstring-test
  (testing "emits the docstring in the def form"
    (is (= '(def X "doc" 42) (regular-def-expansion 'X "doc" 42)))))
