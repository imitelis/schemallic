(ns ^:no-doc schemallic.transforms.props
  "Metadata-prop resolution and application for schema entries.

   Splits ^:prop metadata into entry-level vs type-level props, validates them
   against the base type, and wraps the base with [:fn] constraints or
   gen-only hints (via generator.hints) so props affect both validation
   and generation. Also attaches :json-schema/* hints for JSON Schema/OpenAPI
   output without changing runtime validation or generation."
  (:require
   [clojure.string :as str]
   [schema.core :as s]
   [schemallic.error.core :refer [raise]]
   [schemallic.generator.hints :refer [gen-hints]]
   [schemallic.props.core :refer [collection-props json-schema-const-hints
                                  json-schema-format-names json-schema-formats
                                  json-schema-pattern-hints json-schema-prop-map
                                  json-schema-re-props json-schema-vendor-prop-names
                                  native-type-props numeric-props
                                  pydantic-alias-props string-only-props
                                  type-level-props]]
   [schemallic.props.error :refer [error-message]]
   [schemallic.props.meta :refer [meta-noise-keys]]
   [schemallic.transforms.malli :refer [base->kind]]
   [schemallic.transforms.numeric :refer [decimals->count digits->count]]
   [schemallic.transforms.regex :refer [escape-re string-constraint->re]]
   [schemallic.types.malli :refer [MObject]])
  (:import
   [clojure.lang IObj]))

(s/defn with-props :- MObject
  "Merge a props map into a Malli vector schema [type props? children...],
   creating the props map when absent: [:vector {:min 2} :int].
   Returns the base unchanged when it's not a vector schema."
  [base props]
  (if-not (vector? base)
    base
    (let [existing (when (map? (second base)) (second base))
          children (subvec base (if existing 2 1))]
      (into [(first base) (merge existing props)] children))))

(s/defn json-schema-value-hints :- {s/Keyword s/Any}
  "Map direct value-carrying props to their JSON Schema keywords."
  [props :- {s/Keyword s/Any}]
  (reduce-kv
   (fn [acc prop json-prop]
     (if-let [v (get props prop)]
       (assoc acc json-prop (if (#{:distinct :unique} prop) true v))
       acc))
   {}
   json-schema-prop-map))

(s/defn json-schema-const-value-hints :- {s/Keyword s/Any}
  "Map fixed-value props to their JSON Schema keyword maps."
  [props :- {s/Keyword s/Any}]
  (reduce-kv
   (fn [acc prop hints]
     (if (get props prop) (merge acc hints) acc))
   {}
   json-schema-const-hints))

(s/defn json-schema-format-hint :- (s/maybe {s/Keyword s/Any})
  "Build a JSON Schema format hint for a known :format prop."
  [props :- {s/Keyword s/Any}]
  (when-let [fmt (:format props)]
    (when (contains? json-schema-formats fmt)
      {:json-schema/format (get json-schema-format-names fmt (name fmt))})))

(s/defn json-schema-empty-hint :- (s/maybe {s/Keyword s/Any})
  "Build a kind-aware min/max size hint for :non-empty or :empty."
  [kind :- s/Keyword
   props :- {s/Keyword s/Any}]
  (cond
    (:non-empty props) (if (= :string kind)
                         {:json-schema/minLength 1}
                         {:json-schema/minItems 1})
    (:empty props)     (if (= :string kind)
                         {:json-schema/maxLength 0}
                         {:json-schema/maxItems 0})))

(s/defn json-schema-pattern-hint :- (s/maybe {s/Keyword s/Any})
  "Build pattern/allOf hints for string pattern props without clobbering existing patterns."
  [base :- MObject
   kind :- s/Keyword
   props :- {s/Keyword s/Any}]
  (let [patterns (keep (fn [[prop pattern]]
                         (when (get props prop) pattern))
                       (sort-by key json-schema-pattern-hints))
        existing-pattern? (or (and (vector? base) (= :re (first base)))
                              (and (= :string kind)
                                   (some #(contains? props %)
                                         [:re :pattern :starts-with :ends-with :contains :format])))]
    (cond
      (empty? patterns) nil
      (or existing-pattern? (> (count patterns) 1))
      {:json-schema/allOf (mapv (fn [p] {:pattern p}) patterns)}
      :else {:json-schema/pattern (first patterns)})))

(s/defn json-schema-not-contains-hint :- (s/maybe {s/Keyword s/Any})
  "Build a JSON Schema not/pattern hint for string :not-contains."
  [kind :- s/Keyword
   props :- {s/Keyword s/Any}]
  (when (and (= :string kind) (:not-contains props))
    {:json-schema/not {:type "string"
                       :pattern (str ".*" (escape-re (:not-contains props)) ".*")}}))

(s/defn json-schema-vendor-hint :- (s/maybe {s/Keyword s/Any})
  "Build an x-schemallic-props extension for props with no standard JSON Schema equivalent."
  [base :- MObject
   kind :- s/Keyword
   props :- {s/Keyword s/Any}]
  (let [handled-props
        (into (set (concat (keys json-schema-prop-map)
                           (keys json-schema-const-hints)
                           (keys json-schema-pattern-hints)
                           [:format :non-empty :empty]))
              (cond-> []
                (or (= :string kind) (and (vector? base) (= :re (first base))))
                (into json-schema-re-props)
                (= :string kind) (conj :not-contains)))
        vendor-props
        (into {}
              (keep (fn [[prop v]]
                      (when (and (get props prop)
                                 (not (contains? handled-props prop)))
                        [(get json-schema-vendor-prop-names prop prop)
                         ((get error-message prop) v)])))
              (select-keys props (keys error-message)))]
    (when (seq vendor-props)
      {:json-schema/x-schemallic-props vendor-props})))

(s/defn json-schema-hints :- {s/Keyword s/Any}
  "Build Malli :json-schema/* hint properties for props with a standard
   JSON Schema equivalent. The JSON Schema walker lifts these onto the
   generated schema without affecting validation or generation.
   Pattern hints are emitted under :json-schema/allOf when the base already
   carries a [:re] pattern or multiple pattern props apply, so existing
   patterns are never overwritten. Props with no standard equivalent are
   described under :x-schemallic-props using their humanized messages."
  [base :- MObject
   props :- {s/Keyword s/Any}]
  (let [kind (base->kind base)]
    (merge (json-schema-empty-hint kind props)
           (json-schema-value-hints props)
           (json-schema-const-value-hints props)
           (json-schema-format-hint props)
           (json-schema-pattern-hint base kind props)
           (json-schema-not-contains-hint kind props)
           (json-schema-vendor-hint base kind props))))

(s/defn validate-props :- (s/eq nil)
  "Check prop/type compatibility and throw on invalid combinations.
   Returns nil when valid, throws ex-info with helpful message."
  [base :- MObject
   props :- {s/Keyword s/Any}]
  (let [kind (base->kind base)
        invalid (case kind
                  :numeric    (select-keys props (into string-only-props collection-props))
                  :string     (select-keys props (into numeric-props collection-props))
                  :collection (select-keys props (into numeric-props string-only-props))
                  :other      (select-keys props (into numeric-props (into string-only-props collection-props))))]
    (when (seq invalid)
      (raise :transform/invalid-props
             (str "Invalid props for " (name kind) " type " (pr-str base) ": "
                  (str/join ", " (map (comp name key) invalid))
                  ". These props are only supported on "
                  (case kind
                    :numeric    "numeric types"
                    :string     "strings"
                    :collection "collections"
                    :other      "other types") ".")
             {:props (set (keys invalid))
              :base  base
              :kind  kind}))))

(s/defn wrap-props :- MObject
  "Wrap a Malli schema with :fn constraints from non-native properties.
   Produces [:and base [:fn {:schemallic/prop :gt} pred] ...] -- one wrapper per
   constraint so Malli reports which specific one failed.

   Each [:fn] carries :schemallic/prop in its opts map for error message generation.
   The pred value is also stored as :schemallic/pred for predicate introspection.

   Notes:
   - :min-length/:max-length use count(), not type-native :min/:max
   - :re uses Malli's native [:re] schema for validation and generation
   - :starts-with/:ends-with/:contains use [:re] on string bases; the [:fn]
     is only emitted for non-string bases (e.g. collection :contains)
   - :pattern uses [:re] on string bases (like :starts-with/:ends-with)
   - :max-digits/:decimal-places validate significant digits / fractional
     digits respectively (pydantic max_digits/decimal_places semantics)
   - :pred passes through a raw predicate fn (not wrapped)
   - :fn is an alias of :pred -- raw predicate fn, called with the value
   - collection props get gen-only hints (:gen/fmap, :gen/schema) attached to
     the base via gen-hints so generation produces good data instead of
     relying on such-that
   - Returns base unchanged when no matching props are present"
  [base :- MObject
   props :- {s/Keyword s/Any}]
  (validate-props base props)
  (let [hints (json-schema-hints base props)
        [base re-props] (string-constraint->re base props)
        base (gen-hints base props)
        base (if (seq hints) (with-props base hints) base)
        prop-entries
        (cond-> []
          (:gt props)          (conj [:gt          (fn [x] (> x (:gt props)))])
          (:ge props)          (conj [:ge          (fn [x] (>= x (:ge props)))])
          (:lt props)          (conj [:lt          (fn [x] (< x (:lt props)))])
          (:le props)          (conj [:le          (fn [x] (<= x (:le props)))])
          (:multiple-of props) (conj [:multiple-of (fn [x] (zero? (mod x (:multiple-of props))))])
          (:divisor-of props)  (conj [:divisor-of  (fn [x] (zero? (mod (:divisor-of props) x)))])
          (:positive props)    (conj [:positive    pos?])
          (:negative props)    (conj [:negative    neg?])
          (:even props)        (conj [:even        even?])
          (:odd props)         (conj [:odd         odd?])
          (:finite props)      (conj [:finite      (fn [x] (Double/isFinite (double x)))])
          (:min-digits props)  (conj [:min-digits  (fn [x] (>= (count (str/replace (str x) #"[^0-9]" "")) (:min-digits props)))])
          (:max-digits props)  (conj [:max-digits  (fn [x] (<= (digits->count x) (:max-digits props)))])
          (:decimal-places props) (conj [:decimal-places (fn [x] (<= (decimals->count x) (:decimal-places props)))])
          (:min-length props)  (conj [:min-length  (fn [x] (>= (count x) (:min-length props)))])
          (:max-length props)  (conj [:max-length  (fn [x] (<= (count x) (:max-length props)))])
          (and (:starts-with props) (not (re-props :starts-with)))
          (conj [:starts-with (fn [x] (str/starts-with? x (:starts-with props)))])
          (and (:ends-with props) (not (re-props :ends-with)))
          (conj [:ends-with   (fn [x] (str/ends-with? x (:ends-with props)))])
          (and (:contains props) (not (re-props :contains)))
          (conj [:contains    (fn [x] (if (string? x)
                                        (str/includes? x (:contains props))
                                        (some #(= % (:contains props)) x)))])
          (and (:not-contains props) (not (re-props :not-contains)))
          (conj [:not-contains (fn [x] (if (string? x)
                                         (not (str/includes? x (:not-contains props)))
                                         (not-any? #(= % (:not-contains props)) x)))])
          (:lower-case props)  (conj [:lower-case  (fn [x] (= x (str/lower-case x)))])
          (:upper-case props)  (conj [:upper-case  (fn [x] (= x (str/upper-case x)))])
          (:non-blank props)   (conj [:non-blank   (fn [x] (not (str/blank? x)))])
          (:blank props)       (conj [:blank       str/blank?])
          (:min-count props)   (conj [:min-count   (fn [x] (>= (count x) (:min-count props)))])
          (:max-count props)   (conj [:max-count   (fn [x] (<= (count x) (:max-count props)))])
          (:non-empty props)   (conj [:non-empty   (fn [x] (pos? (count x)))])
          (:empty props)       (conj [:empty       empty?])
          (:distinct props)    (conj [:distinct    (fn [x] (= (count x) (count (set x))))])
          (:unique props)      (conj [:unique      (fn [x] (= (count x) (count (set x))))])
          (:sorted props)      (conj [:sorted      (fn [x] (or (empty? x) (every? (fn [[a b]] (<= (compare a b) 0)) (partition 2 1 x))))])
          (:sorted-desc props) (conj [:sorted-desc (fn [x] (or (empty? x) (every? (fn [[a b]] (>= (compare a b) 0)) (partition 2 1 x))))])
          (:pred props)        (conj [:pred        (:pred props)])
          (:fn props)          (conj [:fn          (:fn props)]))]
    (if (seq prop-entries)
      (into [:and base]
            (mapv (fn [[prop-key pred]]
                    (let [msg-fn (get error-message prop-key)
                          prop-val (get props prop-key)
                          msg     (when msg-fn (msg-fn prop-val))]
                      [:fn {:schemallic/prop  prop-key
                            :schemallic/val prop-val
                            :schemallic/message msg
                            :error/fn (fn [{:keys [_value]} _options]
                                        (or msg (str "must satisfy " (pr-str pred))))}
                       pred]))
                  prop-entries))
      base)))

(s/defn split-props :- [(s/maybe {s/Keyword s/Any}) (s/maybe {s/Keyword s/Any})]
  "Separate a props map into [type-level-props entry-level-props].
   Returns [nil nil] when props is nil."
  [props :- (s/maybe {s/Keyword s/Any})]
  (if props
    [(select-keys props type-level-props)
     (apply dissoc props type-level-props)]
    [nil nil]))

(s/defn normalize-alias-props :- {s/Keyword s/Any}
  "Map pydantic-style alias props (:unique-items) to their
    canonical schemallic props (:distinct)."
  [props :- {s/Keyword s/Any}]
  (reduce-kv (fn [acc k v] (assoc acc (get pydantic-alias-props k k) v))
             {} props))

(s/defn merge-type-props :- MObject
  "Merge type-level properties into a converted Malli type node.
   Native props (:min, :max) go directly on the type node.
   Non-native props are converted to :fn constraints via wrap-props.

   Notes:
   - Vectors like [:tag children...] get native props merged into an opts map,
     creating one if absent: [:tag {:min 18} children...]
   - Bare keywords like :int get wrapped: [:int {:min 18}]
   - :unique-items normalizes to :distinct; :ge/:le are independent
     first-class props (not aliases of :min/:max)"
  [converted :- MObject
   type-props :- {s/Keyword s/Any}]
  (let [type-props (normalize-alias-props type-props)
        native (select-keys type-props native-type-props)
        extra (apply dissoc type-props native)
        base (if (seq native)
               (if (vector? converted)
                 (with-props converted native)
                 [converted native])
               converted)]
    (if (seq extra)
      (wrap-props base extra)
      base)))

(s/defn resolve-props-source :- (s/maybe {s/Keyword s/Any})
  "Resolve where metadata lives for a schema entry.
   Priority: (meta v) > entry-meta[k] > entry-meta[unwrapped-key].
   entry-meta is keyed by the raw map-key form from macro time; for
   s/optional-key that form is the (s/optional-key :k) expression, which
   evaluates to the same OptionalKey record as the schema map's key, so the
   direct lookup matches. The unwrapped-key fallback covers keys whose record
   doesn't match (e.g. entry-meta re-keyed elsewhere).
   Bookkeeping metadata (meta-noise-keys) is stripped since it's not props."
  [v :- s/Any
   k :- s/Any
   entry-meta :- (s/maybe {s/Keyword s/Any})]
  (let [raw (or (not-empty (apply dissoc (meta v) meta-noise-keys))
                (get entry-meta k)
                (when-let [k2 (:k k)]
                  (get entry-meta k2)))]
    (not-empty (apply dissoc raw meta-noise-keys))))

(s/defn extract-all-props
  :- {:type-props   (s/maybe {s/Keyword s/Any})
      :entry-props  (s/maybe {s/Keyword s/Any})
      :v-to-convert s/Any
      :is-nested    s/Bool}
  "Extract and split properties from a schema map entry's value and entry-meta.
   Returns {:type-props <map> :entry-props <map> :v-to-convert <value> :is-nested <bool>}"
  [k :- s/Any
   v :- s/Any
   entry-meta :- (s/maybe {s/Keyword s/Any})]
  (let [props   (resolve-props-source v k entry-meta)
        nested? (and (some? (meta v)) (or (map? v) (set? v)))
        clean-v (if nested?
                  v
                  (if (instance? IObj v)
                    ;; drop prop-bearing metadata but keep the element-meta
                    ;; carrier so handle-vector*/handle-set* can apply it
                    (with-meta v (not-empty (select-keys (meta v) [:schemallic/element-meta])))
                    v))
        [type-props entry-props] (split-props props)]
    {:type-props  type-props
     :entry-props entry-props
     :v-to-convert clean-v
     :is-nested   nested?}))
