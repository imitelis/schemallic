(ns schemallic.unit.comparator.function-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparator.function :refer [fn-name-token fns-equal?]]
   [schemallic.unit.comparator.aux.core :refer [not-ok? ok?]]
   [schemallic.unit.comparator.aux.simple :refer [noop]]))

(deftest fn-name-token-test
  (testing "extracts a stable token for var-backed predicates"
    (doseq [f [even? odd? pos? neg? int? string?]]
      (is (string? (fn-name-token f))
          (str f " should be nameable")))
    (is (= (fn-name-token even?) (fn-name-token even?))))

  (testing "returns nil for an anonymous shorthand"
    (is (nil? (fn-name-token #(> % 0))))))

(deftest fn-name-token-anonymous-fn-test
  (testing "returns nil for an anonymous fn form"
    (is (nil? (fn-name-token (fn [x] (even? x)))))))

(deftest fns-equal?-test
  (testing "identical predicates are equal"
    (ok? (fns-equal? even? even? noop))
    (ok? (fns-equal? pos? pos? noop)))

  (testing "different-named predicates are not equal"
    (not-ok? (fns-equal? pos? neg? noop))
    (not-ok? (fns-equal? even? odd? noop))
    (not-ok? (fns-equal? int? string? noop))))

(deftest fns-equal?-anonymous-test
  (testing "anonymous functions fall back to permissive equality"
    (ok? (fns-equal? #(> % 0) #(> % 0) noop))
    (ok? (fns-equal? #(> % 0) #(< % 0) noop))
    (ok? (fns-equal? even? #(> % 0) noop))
    (ok? (fns-equal? #(> % 0) even? noop)))

  (testing "is symmetric"
    (doseq [[a b] [[pos? neg?] [neg? pos?]
                   [even? odd?] [odd? even?]
                   [int? string?] [string? int?]]]
      (is (= (fns-equal? a b noop) (fns-equal? b a noop))))
    (is (= (fns-equal? #(> % 0) even? noop)
           (fns-equal? even? #(> % 0) noop))))

  (testing "reports a mismatch through the debug fn"
    (let [calls (atom [])
          debug (fn [& args] (swap! calls conj args))]
      (not-ok? (fns-equal? pos? neg? debug))
      (is (= "Function mismatch:" (ffirst @calls)))
      (is (= 3 (count (first @calls)))))))
