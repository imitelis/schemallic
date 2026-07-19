(ns schemallic.transforms.props
  (:require
   [clojure.string :as str]
   [schemallic.transforms.re :refer [string-constraint->re]]
   [schemallic.types.props :refer [native-type-props prop-messages type-level-props]])
  (:import
   [clojure.lang IObj]))

(defn wrap-props
  "Wrap a Malli schema with :fn constraints from non-native properties.
   Produces [:and base [:fn {:schemallic/prop :gt} pred] ...] -- one wrapper per
   constraint so Malli reports which specific one failed.

   Each [:fn] carries :schemallic/prop in its opts map for error message generation.
   The pred value is also stored as :schemallic/pred for predicate introspection.

   Notes:
   - :min-length/:max-length use count(), not type-native :min/:max
   - :re uses Malli's native [:re] schema for validation and generation
   - :pred passes through a raw predicate fn (not wrapped)
   - Returns base unchanged when no matching props are present"
  [base props]
  (let [base (string-constraint->re base props)
        prop-entries
        (cond-> []
          (:gt props)          (conj [:gt          (fn [x] (> x (:gt props)))])
          (:lt props)          (conj [:lt          (fn [x] (< x (:lt props)))])
          (:multiple-of props) (conj [:multiple-of (fn [x] (zero? (mod x (:multiple-of props))))])
          (:positive props)    (conj [:positive    pos?])
          (:negative props)    (conj [:negative    neg?])
          (:even props)        (conj [:even        even?])
          (:odd props)         (conj [:odd         odd?])
          (:min-length props)  (conj [:min-length  (fn [x] (>= (count x) (:min-length props)))])
          (:max-length props)  (conj [:max-length  (fn [x] (<= (count x) (:max-length props)))])
          (:starts-with props) (conj [:starts-with (fn [x] (str/starts-with? x (:starts-with props)))])
          (:ends-with props)   (conj [:ends-with   (fn [x] (str/ends-with? x (:ends-with props)))])
          (:contains props)    (conj [:contains    (fn [x] (if (string? x)
                                                             (str/includes? x (:contains props))
                                                             (some #(= % (:contains props)) x)))])
          (:lower-case props)  (conj [:lower-case  (fn [x] (= x (str/lower-case x)))])
          (:upper-case props)  (conj [:upper-case  (fn [x] (= x (str/upper-case x)))])
          (:non-blank props)   (conj [:non-blank   (fn [x] (not (str/blank? x)))])
          (:min-count props)   (conj [:min-count   (fn [x] (>= (count x) (:min-count props)))])
          (:max-count props)   (conj [:max-count   (fn [x] (<= (count x) (:max-count props)))])
          (:non-empty props)   (conj [:non-empty   (fn [x] (pos? (count x)))])
          (:empty props)       (conj [:empty       empty?])
          (:distinct props)    (conj [:distinct    (fn [x] (= (count x) (count (set x))))])
          (:sorted props)      (conj [:sorted      (fn [x] (or (empty? x) (apply <= x)))])
          (:sorted-desc props) (conj [:sorted-desc (fn [x] (or (empty? x) (apply >= x)))])
          (:pred props)        (conj [:pred        (:pred props)]))]
    (if (seq prop-entries)
      (into [:and base]
            (mapv (fn [[prop-key pred]]
                    (let [msg-fn (get prop-messages prop-key)
                          prop-val (get props prop-key)
                          msg     (when msg-fn (msg-fn prop-val))]
                      [:fn {:schemallic/prop  prop-key
                            :schemallic/value prop-val
                            :schemallic/message msg
                            :error/fn (fn [{:keys [_value]} _options]
                                        (or msg (str "must satisfy " (pr-str pred))))}
                       pred]))
                  prop-entries))
      base)))

(defn split-props
  "Separate a props map into [type-level-props entry-level-props].
   Returns [nil nil] when props is nil."
  [props]
  (if props
    [(select-keys props type-level-props)
     (apply dissoc props type-level-props)]
    [nil nil]))

(defn merge-type-props
  "Merge type-level properties into a converted Malli type node.
   Native props (:min, :max) go directly on the type node.
   Non-native props are converted to :fn constraints via wrap-props.

   Notes:
   - Vectors like [:tag children...] get native props merged into an opts map,
     creating one if absent: [:tag {:min 18} children...]
   - Bare keywords like :int get wrapped: [:int {:min 18}]"
  [converted type-props]
  (let [native (select-keys type-props native-type-props)
        extra (apply dissoc type-props native)
        base (if (seq native)
               (if (vector? converted)
                 (let [tag (first converted)
                       existing (when (map? (second converted)) (second converted))
                       tail (if existing (drop 2 converted) (rest converted))]
                   (into [tag (merge existing native)] tail))
                 [converted native])
               converted)]
    (if (seq extra)
      (wrap-props base extra)
      base)))

(defn resolve-props-source
  "Resolve where metadata lives for a schema entry.
   Priority: (meta v) > entry-meta[key] > entry-meta[unwrapped-key].
   The third case handles s/optional-key where the key is an OptionalKey record,
   not a plain keyword — entry-meta stores plain keywords as keys."
  [v k entry-meta]
  (or (some-> (meta v) not-empty)
      (get entry-meta k)
      (when-let [k2 (:k k)]
        (get entry-meta k2))))

(defn extract-all-props
  "Extract and split properties from a schema map entry's value and entry-meta.
   Returns {:type-props <map> :entry-props <map> :v-to-convert <value> :is-nested <bool>}"
  [k v entry-meta]
  (let [props   (resolve-props-source v k entry-meta)
        nested? (and (some? (meta v)) (or (map? v) (set? v)))
        clean-v (if nested?
                  v
                  (cond-> v (instance? IObj v) (with-meta nil)))
        [type-props entry-props] (split-props props)]
    {:type-props  type-props
     :entry-props entry-props
     :v-to-convert clean-v
     :is-nested   nested?}))
