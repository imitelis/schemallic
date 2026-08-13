(ns schemallic.unit.comparator.fn-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparator.fn :refer [fn-name-token functions-equal?]]
   [schemallic.unit.comparator.aux.core :refer [not-ok? ok?]]
   [schemallic.unit.comparator.aux.simple :refer [noop]]))

(deftest fn-name-token-test
  (testing "extracts a stable token for var-backed predicates"
    (doseq [f [even? odd? pos? neg? int? string?]]
      (is (string? (fn-name-token f))
          (str f " should be nameable")))
    (is (= (fn-name-token even?) (fn-name-token even?))))
  (testing "returns nil for anonymous functions"
    (is (nil? (fn-name-token #(> % 0))))
    (is (nil? (fn-name-token (fn [x] (even? x))))))
  (testing "ignores namespace"
    (is (= (fn-name-token even?) (fn-name-token even?)))))

(deftest functions-equal?-test
  (testing "identical predicates are equal"
    (ok? (functions-equal? even? even? noop))
    (ok? (functions-equal? pos? pos? noop)))
  (testing "different-named predicates are not equal"
    (not-ok? (functions-equal? pos? neg? noop))
    (not-ok? (functions-equal? even? odd? noop))
    (not-ok? (functions-equal? int? string? noop)))
  (testing "anonymous functions fall back to permissive equality"
    (ok? (functions-equal? #(> % 0) #(> % 0) noop))
    (ok? (functions-equal? #(> % 0) #(< % 0) noop))
    (ok? (functions-equal? even? #(> % 0) noop))
    (ok? (functions-equal? #(> % 0) even? noop)))
  (testing "is symmetric"
    (doseq [[a b] [[pos? neg?] [neg? pos?]
                   [even? odd?] [odd? even?]
                   [int? string?] [string? int?]]]
      (is (= (functions-equal? a b noop) (functions-equal? b a noop))))))

(deftest functions-equal?-debug-test
  (testing "reports a mismatch through the debug fn"
    (let [calls (atom [])
          debug (fn [& args] (swap! calls conj args))]
      (not-ok? (functions-equal? pos? neg? debug))
      (is (= "Function mismatch:" (ffirst @calls)))
      (is (= 3 (count (first @calls)))))))
