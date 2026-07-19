(ns schemallic.unit.transforms.re-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.transforms.re :refer [escape-re string-constraint->re]]))

(deftest escape-re-test
  (testing "escapes regex metacharacters"
    (is (= "hello" (escape-re "hello")))
    (is (= "a[+]b" (escape-re "a+b")))
    (is (= "a[*]b" (escape-re "a*b")))
    (is (= "a[?]b" (escape-re "a?b")))
    (is (= "a[(]b" (escape-re "a(b")))
    (is (= "a[)]b" (escape-re "a)b")))
    (is (= "a[[]b" (escape-re "a[b")))
    (is (= "a[]]b" (escape-re "a]b")))
    (is (= "a[{]b" (escape-re "a{b")))
    (is (= "a[}]b" (escape-re "a}b")))
    (is (= "a[\\]b" (escape-re "a\\b")))
    (is (= "a[|]b" (escape-re "a|b")))
    (is (= "a[^]b" (escape-re "a^b")))
    (is (= "a[$]b" (escape-re "a$b"))))

  (testing "escapes dots with character class"
    (is (= "a[.]b" (escape-re "a.b")))
    (is (= "foo[.]bar[.]baz" (escape-re "foo.bar.baz"))))

  (testing "handles mixed content"
    (is (= "file[.]txt[+]" (escape-re "file.txt+")))))

(deftest string-constraint->re-test
  (testing "returns base unchanged when no string constraints"
    (is (= :string (string-constraint->re :string {})))
    (is (= :string (string-constraint->re :string {:positive true}))))

  (testing ":re uses the provided regex directly"
    (let [result (string-constraint->re :string {:re #"^[a-z]+$"})]
      (is (= :re (first result)))
      (is (= (str #"^[a-z]+$") (str (second result))))))

  (testing ":starts-with produces ^prefix.* pattern"
    (let [[tag re] (string-constraint->re :string {:starts-with "AB-"})]
      (is (= :re tag))
      (is (m/validate [tag re] "AB-123"))
      (is (m/validate [tag re] "AB-"))
      (is (not (m/validate [tag re] "CD-123")))))

  (testing ":ends-with produces .*suffix$ pattern"
    (let [[tag re] (string-constraint->re :string {:ends-with ".clj"})]
      (is (= :re tag))
      (is (m/validate [tag re] "foo.clj"))
      (is (m/validate [tag re] ".clj"))
      (is (not (m/validate [tag re] "foo.cljs")))))

  (testing ":contains produces .*substring.* pattern for string base"
    (let [[tag re] (string-constraint->re :string {:contains "admin"})]
      (is (= :re tag))
      (is (m/validate [tag re] "admin-user"))
      (is (m/validate [tag re] "the admin panel"))
      (is (not (m/validate [tag re] "root-user")))))

  (testing ":contains leaves collection base unchanged"
    (is (= [:vector :int] (string-constraint->re [:vector :int] {:contains 42}))))

  (testing ":starts-with leaves non-string base unchanged"
    (is (= [:vector :int] (string-constraint->re [:vector :int] {:starts-with "AB-"}))))

  (testing "priority: :re takes precedence over :starts-with"
    (let [result (string-constraint->re :string {:re #"^x$" :starts-with "AB-"})]
      (is (= :re (first result)))
      (is (= (str #"^x$") (str (second result)))))))
