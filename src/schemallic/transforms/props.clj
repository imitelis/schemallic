(ns schemallic.transforms.props
  (:require
   [clojure.string :as str]
   [schemallic.types.props :refer [native-type-props type-level-props]])
  (:import
   [clojure.lang IObj]))

(defn wrap-props
  "Wrap a Malli schema with :fn constraints from non-native properties.
   Produces [:and base [:fn pred1] [:fn pred2] ...] -- one wrapper per
   constraint so Malli reports which specific one failed.

   Notes:
   - :min-length/:max-length use count(), not type-native :min/:max
   - :re uses re-matches (full string match), not re-find
   - :pred passes through a raw predicate fn (not wrapped)
   - Returns base unchanged when no matching props are present"
  [base props]
  (let [preds (cond-> []
                (:gt props)          (conj (fn [x] (> x (:gt props))))
                (:lt props)          (conj (fn [x] (< x (:lt props))))
                (:multiple-of props) (conj (fn [x] (zero? (mod x (:multiple-of props)))))
                (:positive props)    (conj pos?)
                (:negative props)    (conj neg?)
                (:even props)        (conj even?)
                (:odd props)         (conj odd?)
                (:min-length props)  (conj (fn [x] (>= (count x) (:min-length props))))
                (:max-length props)  (conj (fn [x] (<= (count x) (:max-length props))))
                (:re props)          (conj (fn [x] (when (string? x) (re-matches (:re props) x))))
                (:lower-case props)  (conj (fn [x] (= x (str/lower-case x))))
                (:upper-case props)  (conj (fn [x] (= x (str/upper-case x))))
                (:non-blank props)   (conj (fn [x] (not (str/blank? x))))
                (:min-count props)   (conj (fn [x] (>= (count x) (:min-count props))))
                (:max-count props)   (conj (fn [x] (<= (count x) (:max-count props))))
                (:distinct props)    (conj (fn [x] (= (count x) (count (set x)))))
                (:sorted props)      (conj (fn [x] (or (empty? x) (apply <= x))))
                (:pred props)        (conj (:pred props)))]
    (if (seq preds)
      (into [:and base] (mapv #(vector :fn %) preds))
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
