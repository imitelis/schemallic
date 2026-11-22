(ns ^:no-doc schemallic.operator.parsers
  "Parsers and map-schema transformations shared by the operator internals.

   parse-map-entries splits a map schema into props/entries/required/optional,
   entry-by-key indexes entries for lookup, and extend-map-schema/patch-schema
   implement additive extension and recursive patching for operator.core."
  (:require
   [schema.core :as s]
   [schemallic.checks.malli :refer [both-maps?]]
   [schemallic.types.malli :refer [MObject]]))

(s/defn optional-entry? :- s/Bool
  "Returns true when a Malli map entry has {:optional true} in its properties."
  [entry :- s/Any]
  (and (vector? entry)
       (= 3 (count entry))
       (map? (second entry))
       (true? (:optional (second entry)))))

(s/defn parse-map-entries :- {:props    (s/maybe {s/Keyword s/Any})
                              :entries  [s/Any]
                              :required {s/Keyword s/Any}
                              :optional {s/Keyword s/Any}}
  "Extracts props, all entries, required entries, and optional entries from a Malli [:map ...] schema.
   Handles both [:map opts-map entry ...] and [:map entry ...] forms.
   Returns a map with:
   - :props     — the opts map (e.g. {:closed true}) or nil
   - :entries   — all vector entries (preserves original form)
   - :required  — entries keyed by field name (2-element entries)
   - :optional  — entries keyed by field name (3-element entries with {:optional true})"
  [m :- MObject]
  (let [rest-elts  (rest m)
        props      (when (and (>= (count rest-elts) 1) (map? (first rest-elts)))
                     (first rest-elts))
        entries    (filter vector? (if props (rest rest-elts) rest-elts))
        req        (into {} (keep (fn [e] (when-not (optional-entry? e) [(first e) e])) entries))
        opt        (into {} (keep (fn [e] (when (optional-entry? e) [(first e) e])) entries))]
    {:props props
     :entries (vec entries)
     :required req
     :optional opt}))

(s/defn entry-by-key :- {s/Keyword s/Any}
  "Index map entries by their key for fast lookup.
   Returns a map of {key -> entry-vector}."
  [entries :- [s/Any]]
  (into {} (map (fn [entry] [(first entry) entry]) entries)))

(declare patch-schema)

(s/defn extend-map-schema :- MObject
  "Recursively extend m1 with new keys from m2 without overwriting existing keys."
  [m1 :- MObject
   m2 :- MObject]
  (if (both-maps? m1 m2)
    (let [{m1-props :props m1-entries :entries} (parse-map-entries m1)
          {m2-entries :entries}                 (parse-map-entries m2)
          entries1 (entry-by-key m1-entries)
          entries2 (entry-by-key m2-entries)
          base     (if m1-props [:map m1-props] [:map])]
      (into base
            (concat
             (for [[k e1] entries1]
               (if-let [e2 (get entries2 k)]
                 (let [s1 (last e1) s2 (last e2)]
                   (if (and (sequential? s1) (sequential? s2)
                            (= :map (first s1)) (= :map (first s2)))
                     (let [extended (extend-map-schema s1 s2)]
                       (if (= 3 (count e1))
                         [(first e1) (second e1) extended]
                         [(first e1) extended]))
                     e1))
                 e1))
             (for [e2 m2-entries
                   :when (not (contains? entries1 (first e2)))]
               e2))))
    m1))

(s/defn patch-map-entry :- s/Any
  "Patch one map entry, preserving non-optional entry props."
  [e1 :- s/Any
   e2 :- s/Any]
  (let [k    (first e1)
        opts (when (= 3 (count e1))
               (let [o (dissoc (second e1) :optional)]
                 (when (seq o) o)))
        ps   (patch-schema (last e1) (last e2))]
    (if opts [k opts ps] [k ps])))

(s/defn patch-schema :- MObject
  "Recursively patch m1 with the structure and keys from m2."
  [m1 :- MObject
   m2 :- MObject]
  (cond
    (and (sequential? m1) (sequential? m2)
         (= :map (first m1)) (= :map (first m2)))
    (let [{m1-props :props m1-entries :entries} (parse-map-entries m1)
          {m2-entries :entries}                 (parse-map-entries m2)
          entries1 (entry-by-key m1-entries)
          entries2 (entry-by-key m2-entries)
          patched  (merge-with patch-map-entry entries1 entries2)]
      (if m1-props
        (into [:map m1-props] (vals patched))
        (into [:map] (vals patched))))

    (and (sequential? m1) (sequential? m2)
         (= :map-of (first m1)) (= :map-of (first m2)))
    (let [m1-props? (and (>= (count m1) 4) (map? (nth m1 1)))
          m2-props? (and (>= (count m2) 4) (map? (nth m2 1)))
          m1-val-idx (if m1-props? 3 2)
          m2-key-idx (if m2-props? 2 1)
          m2-val-idx (if m2-props? 3 2)
          m1-val (nth m1 m1-val-idx nil)
          m2-key (nth m2 m2-key-idx nil)
          m2-val (nth m2 m2-val-idx nil)]
      (if (and m1-val m2-key m2-val)
        [:map-of m2-key (patch-schema m1-val m2-val)]
        m1))

    :else m2))
