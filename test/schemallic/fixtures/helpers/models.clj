(ns schemallic.fixtures.helpers.models
  (:import [java.time Instant]
           [java.util UUID]))

(def fixed-instant (Instant/parse "2024-01-01T00:00:00Z"))

(defn instant [] fixed-instant)

(defn uuid [n]
  (UUID/fromString (format "00000000-0000-4000-8000-%012d" n)))

(defn custom-string-fn [x]
  (and (string? x) (> (count x) 5)))

(defn valid-auth-fn? [f]
  (and (fn? f)
       (= 2 (count (first (:arglists (meta f)))))))

(defn username-valid? [s]
  (and (string? s) (re-matches #"^[a-zA-Z0-9_]{3,20}$" s)))

(defn metadata-value-valid? [v]
  (cond
    (string? v) (< (count v) 100)
    (number? v) (pos? v)
    (symbol? v) (= v 'valid)
    :else false))

(defn params-value-valid? [v]
  (cond
    (keyword? v) (= v :required)
    (symbol? v) v
    (fn? v) v
    :else false))

(defn response-validator? [f]
  (boolean
   (and (fn? f)
        (contains? (meta f) :schema))))

(defn auth-valid? [v]
  (cond
    (and (map? v)
         (contains? v :type)
         (contains? v :validator)
         (fn? (:validator v))) true
    (= (:type v) :none) true
    :else false))

(defn non-negative-number? [n]
  (and (number? n) (>= n 0)))

(defn short-string? [s]
  (and (string? s) (< (count s) 50)))

(defn boolean-value? [v]
  (boolean? v))

(def symbol-state?
  #{'unknown 'pending 'active})

(defn behavior-state-valid? [v]
  (cond
    (symbol? v) true
    (map? v) (every? keyword? (keys v))
    :else false))

(defn function-valid? [f]
  (and (fn? f)
       (= 2 (count (first (:arglists (meta f)))))))

(def arity-1-fn?
  (with-meta
    (fn [x] x)
    {:arglists '([x])}))

(defn version-string? [s]
  (and (string? s)
       (re-matches #"^\d+\.\d+$" s)))

(defn property-value-valid? [v]
  (cond
    (number? v) (non-negative-number? v)
    (string? v) (short-string? v)
    (boolean? v) (boolean-value? v)
    (symbol? v) (symbol-state? v)
    :else false))

(defn input-value-valid? [v]
  (cond
    (string? v) (seq v)
    (symbol? v) (= v 'auto)
    (fn? v) true
    :else false))

(defn longer-than-three?
  [s]
  (> (count s) 3))
