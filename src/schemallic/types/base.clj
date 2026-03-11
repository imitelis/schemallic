(ns schemallic.types.base)

(def AlphaChars
  "Sequence of characters a-z, A-Z, and 0-9 for random string generation"
  (concat (map char (range 97 123))
          (map char (range 65 91))
          (map char (range 48 58))))

(def ReQuantifiers
  "Common regex quantifiers for random pattern generation"
  ["*" "+" "?" ""])

(def FnPreds
  "Collection of common function predicates for testing"
  [fn? pos? even? odd? string? integer? number? boolean? keyword? symbol? uuid? inst? any? nil?])
