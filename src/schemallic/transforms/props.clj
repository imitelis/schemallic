(ns schemallic.transforms.props
  (:require
   [clojure.string :as str]
   [schemallic.types.props :refer [native-type-props type-level-props]])
  (:import
   [clojure.lang IObj]))

(defn wrap-props
  "Wrap a Malli schema with :fn constraints from non-native properties.
   Produces [:and base [:fn pred1] [:fn pred2] ...]."
  [base props]
  ;; Build one predicate fn per non-native property key that's actually present.
  ;; cond-> passes [] through each check and only conj's when the key exists.
  (let [preds (cond-> []
                (:gt props)          (conj (fn [x] (> x (:gt props))))
                (:lt props)          (conj (fn [x] (< x (:lt props))))
                (:multiple-of props) (conj (fn [x] (zero? (mod x (:multiple-of props)))))
                (:positive props)    (conj pos?)
                (:negative props)    (conj neg?)
                (:even props)        (conj even?)
                (:odd props)         (conj odd?)
                ;; These use count() for strings/collections, unlike type-native
                ;; :min/:max which get placed directly on the Malli type node.
                (:min-length props)  (conj (fn [x] (>= (count x) (:min-length props))))
                (:max-length props)  (conj (fn [x] (<= (count x) (:max-length props))))
                ;; :re uses re-matches which requires a full string match, unlike re-find.
                (:re props)          (conj (fn [x] (when (string? x) (re-matches (:re props) x))))
                (:lower-case props)  (conj (fn [x] (= x (str/lower-case x))))
                (:upper-case props)  (conj (fn [x] (= x (str/upper-case x))))
                (:non-blank props)   (conj (fn [x] (not (str/blank? x))))
                (:min-count props)   (conj (fn [x] (>= (count x) (:min-count props))))
                (:max-count props)   (conj (fn [x] (<= (count x) (:max-count props))))
                (:distinct props)    (conj (fn [x] (= (count x) (count (set x)))))
                (:sorted props)      (conj (fn [x] (apply <= x)))
                ;; :pred is special -- it takes a user-supplied predicate fn directly.
                (:pred props)        (conj (:pred props)))]
    (if (seq preds)
      ;; Each predicate gets its own [:fn ...] wrapper so Malli reports
      ;; which specific constraint failed, not a generic error.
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
   Non-native props are converted to :fn constraints via wrap-props."
  [converted type-props]
  (let [native (select-keys type-props native-type-props)
        extra (apply dissoc type-props native)
        base (if (seq native)
               (if (vector? converted)
                 ;; A Malli vector is either [:tag {:opts} children...] or
                 ;; [:tag children...] if there's no opts map. We merge native
                 ;; props into whatever opts map is already there, or create one.
                 (let [tag (first converted)
                       ;; Is the second element an opts map? If so grab it.
                       existing (when (map? (second converted)) (second converted))
                       ;; Everything after tag+opts (or after tag if no opts)
                       tail (if existing (drop 2 converted) (rest converted))]
                   (into [tag (merge existing native)] tail))
                 ;; Bare keyword like :int needs wrapping into [:int {:min 18}].
                 [converted native])
               converted)]
    (if (seq extra)
      (wrap-props base extra)
      base)))

(defn extract-all-props
  "Extract and split properties from a schema map entry's value and entry-meta.
   Returns {:type-props <map> :entry-props <map> :v-to-convert <value> :is-nested <bool>}"
  [k v entry-meta]
  (let [v-meta (some-> (meta v) not-empty)
        all-props (or v-meta
                      (get entry-meta k)
                      (when-let [k2 (:k k)] (get entry-meta k2)))
        is-nested (and v-meta (or (map? v) (set? v)))
        v-to-convert (if is-nested
                       v
                       (if (instance? IObj v)
                         (with-meta v nil)
                         v))
        [type-props entry-props] (split-props all-props)]
    {:type-props type-props
     :entry-props entry-props
     :v-to-convert v-to-convert
     :is-nested is-nested}))
