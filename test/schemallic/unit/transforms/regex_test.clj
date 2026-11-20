(ns schemallic.unit.transforms.regex-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [malli.generator :refer [generate]]
   [schemallic.transforms.regex :refer [escape-re string-constraint->re]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest escape-re-test
  (testing "escapes regex metacharacters"
    (is (= "hello" (escape-re "hello")))
    (is (= "a[+]b" (escape-re "a+b")))
    (is (= "a[*]b" (escape-re "a*b")))
    (is (= "a[?]b" (escape-re "a?b")))
    (is (= "a[(]b" (escape-re "a(b")))
    (is (= "a[)]b" (escape-re "a)b")))
    (is (= "a\\[b" (escape-re "a[b")))
    (is (= "a[]]b" (escape-re "a]b")))
    (is (= "a[{]b" (escape-re "a{b")))
    (is (= "a[}]b" (escape-re "a}b")))
    (is (= "a[\\\\]b" (escape-re "a\\b")))
    (is (= "a[|]b" (escape-re "a|b")))
    (is (= "a\\^b" (escape-re "a^b")))
    (is (= "a[$]b" (escape-re "a$b"))))

  (testing "escapes dots with character class"
    (is (= "a[.]b" (escape-re "a.b")))
    (is (= "foo[.]bar[.]baz" (escape-re "foo.bar.baz"))))

  (testing "handles mixed content"
    (is (= "file[.]txt[+]" (escape-re "file.txt+")))))

(deftest escape-re-produces-valid-and-generatable-re-test
  (testing "every escaped pattern compiles as valid regex and matches its own literal"
    (doseq [constraint ["a.b+c?d(e)f[g]h{i}j|k^l$m\\n"
                        "[.]"
                        "a]b[c"
                        "^\\d{2,4}$"
                        "a-b"
                        "x y"]]
      (let [pattern (escape-re constraint)]
        (is (re-matches (re-pattern pattern) constraint)
            (str "escape-re must emit a valid pattern, got: " (pr-str pattern))))))

  (testing "metachar-heavy constraint-derived [:re] schemas generate matching values in prod"
    (doseq [[props sample] [[{:starts-with "a.b+c?d(e)f[g]h{i}j|k^l$m\\n"}
                             "a.b+c?d(e)f[g]h{i}j|k^l$m\\n-xyz"]
                            [{:contains "a]b[c"} "xxa]b[cyy"]
                            [{:ends-with "^v2"} "api^v2"]]]
      (let [[base _] (string-constraint->re :string props)]
        (is (m/validate base sample))
        (is (m/validate base (generate base {:seed 42})))))))

(deftest string-constraint->re-base-and-re-test
  (testing "returns base unchanged and consumes nothing when no string constraints"
    (is (= [:string #{}] (string-constraint->re :string {})))
    (is (= [:string #{}] (string-constraint->re :string {:positive true}))))

  (testing ":re uses the provided regex directly, consuming nothing"
    (let [[base consumed] (string-constraint->re :string {:re #"^[a-z]+$"})]
      (is (= :re (first base)))
      (is (= (str #"^[a-z]+$") (str (second base))))
      (is (= #{} consumed)))))

(deftest string-constraint->re-pattern-test
  (testing ":pattern uses the pattern directly and consumes :pattern"
    (let [[base consumed] (string-constraint->re :string {:pattern "^[a-z]+$"})]
      (is (= :re (first base)))
      (is (= #{:pattern} consumed))
      (is (m/validate base "abc"))
      (is (not (m/validate base "abc1")))
      (is (not (m/validate base "AbC")))))

  (testing ":pattern attaches friendly message mentioning the pattern"
    (let [[base _] (string-constraint->re :string {:pattern "^[0-9]{3}$"})]
      (is (= "must match the pattern ^[0-9]{3}$" (:schemallic/message (second base))))
      (is (= "must match the pattern ^[0-9]{3}$" ((:error/fn (second base)) {:value "abc"} nil))))))

(deftest string-constraint->re-pattern-edges-test
  (testing ":pattern leaves non-string base unchanged"
    (is (= [[:int] #{}] (string-constraint->re [:int] {:pattern "^[a-z]+$"}))))

  (testing "priority: :re takes precedence over :pattern"
    (let [[base consumed] (string-constraint->re :string {:re #"^x$" :pattern "^[a-z]+$"})]
      (is (= :re (first base)))
      (is (= (str #"^x$") (str (second base))))
      (is (= #{} consumed))))

  (testing "[:re] from :pattern still generates matching values"
    (let [[base _] (string-constraint->re :string {:pattern "^[a-z]{4}$"})]
      (is (m/validate base (generate base {:seed 42}))))))

(deftest string-constraint->re-affixes-and-contains-test
  (testing ":starts-with produces ^prefix.* pattern and consumes :starts-with"
    (let [[base consumed] (string-constraint->re :string {:starts-with "AB-"})]
      (is (= :re (first base)))
      (is (= #{:starts-with} consumed))
      (is (m/validate base "AB-123"))
      (is (m/validate base "AB-"))
      (is (not (m/validate base "CD-123")))))

  (testing ":ends-with produces .*suffix$ pattern and consumes :ends-with"
    (let [[base consumed] (string-constraint->re :string {:ends-with ".clj"})]
      (is (= :re (first base)))
      (is (= #{:ends-with} consumed))
      (is (m/validate base "foo.clj"))
      (is (m/validate base ".clj"))
      (is (not (m/validate base "foo.cljs")))))

  (testing ":contains produces .*substring.* pattern for string base"
    (let [[base consumed] (string-constraint->re :string {:contains "admin"})]
      (is (= :re (first base)))
      (is (= #{:contains} consumed))
      (is (m/validate base "admin-user"))
      (is (m/validate base "the admin panel"))
      (is (not (m/validate base "root-user"))))))

(deftest string-constraint->re-format-test
  (testing ":format accepts well-formed samples for every known format"
    (doseq [[fmt sample] {:email     "ana@example.com"
                          :uuid      "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"
                          :uri       "mailto:ana@example.com"
                          :url       "https://example.com/x"
                          :date      "2024-05-01"
                          :date-time "2024-05-01T10:00:00Z"
                          :time      "23:59:59"
                          :ipv4      "192.168.1.1"
                          :ipv6      "2001:0db8:85a3:0000:0000:8a2e:0370:7334"
                          :phone     "+351912345678"
                          :slug      "my-post-title-2"
                          :semver    "1.2.3"
                          :color     "#FF5733"
                          :base64    "SGVsbG8="}]
      (let [[base consumed] (string-constraint->re :string {:format fmt})]
        (is (= #{:format} consumed) (name fmt))
        (is (m/validate base sample) (name fmt)))))

  (testing ":format rejects malformed values with a friendly message"
    (let [[base _] (string-constraint->re :string {:format :email})]
      (is (not (m/validate base "nope@@x")))
      (is (not (m/validate base "ana@example")))
      (is (= "must be a valid email" (:schemallic/message (second base)))))
    (let [[base _] (string-constraint->re :string {:format :color})]
      (is (not (m/validate base "#GGHH11")))
      (is (not (m/validate base "FF5733"))
          "missing #")
      (is (not (m/validate base "#12345"))
          "bad length"))
    (let [[base _] (string-constraint->re :string {:format :base64})]
      (is (not (m/validate base "SGVsbG8"))
          "unpadded length not multiple of 4")
      (is (not (m/validate base "ab=d"))
          "misplaced padding")))

  (testing ":format raises on unknown format keywords"
    (is (thrown? ExceptionInfo (string-constraint->re :string {:format :teleport})))))

(deftest string-constraint->re-messages-and-generation-test
  (testing ":format leaves non-string base unchanged"
    (is (= [[:int] #{}] (string-constraint->re [:int] {:format :email}))))

  (testing "string constraints attach friendly error messages to [:re]"
    (doseq [[props expected] [[{:contains "admin"}    "must contain \"admin\""]
                              [{:starts-with "AB-"}   "must start with \"AB-\""]
                              [{:ends-with ".clj"}    "must end with \".clj\""]]]
      (let [[base _] (string-constraint->re :string props)]
        (is (= expected (:schemallic/message (second base))))
        (is (= expected ((:error/fn (second base)) {:value "wrong"} nil))))))

  (testing "[:re] still generates valid values"
    (doseq [props [{:contains "admin"} {:starts-with "AB-"} {:ends-with ".clj"}]]
      (let [[base _] (string-constraint->re :string props)]
        (is (m/validate base (generate base {:seed 42}))))))

  (testing ":contains leaves collection base unchanged"
    (is (= [[:vector :int] #{}] (string-constraint->re [:vector :int] {:contains 42}))))

  (testing ":starts-with leaves non-string base unchanged"
    (is (= [[:vector :int] #{}] (string-constraint->re [:vector :int] {:starts-with "AB-"}))))

  (testing "priority: :re takes precedence over :starts-with"
    (let [[base consumed] (string-constraint->re :string {:re #"^x$" :starts-with "AB-"})]
      (is (= :re (first base)))
      (is (= (str #"^x$") (str (second base))))
      (is (= #{} consumed)))))

(deftest string-constraint->re-unicode-affixes-test
  (testing "unicode affixes are escaped and matched literally"
    (let [[base consumed] (string-constraint->re :string {:starts-with "λ-"})]
      (is (= #{:starts-with} consumed))
      (is (m/validate base "λ-ok"))
      (is (not (m/validate base "x-ok"))))))
