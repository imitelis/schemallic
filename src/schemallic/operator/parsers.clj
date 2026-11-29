(ns ^:no-doc schemallic.operator.parsers
  "Parsers for Malli `[:map ...]` schemas, shared by the operator internals.

   `parse-map-entries` splits a map schema into props/entries/required/optional
   (handling both the `[:map opts ...]` and `[:map entry ...]` forms) and
   `entry-by-key` indexes entries for fast lookup."
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn optional-entry? :- s/Bool
  "Returns true when a Malli map entry has `{:optional true}` in its properties."
  [entry :- s/Any]
  (and (vector? entry)
       (= 3 (count entry))
       (map? (second entry))
       (true? (:optional (second entry)))))

(s/defn parse-map-entries :- {:props    (s/maybe {s/Keyword s/Any})
                              :entries  [s/Any]
                              :required {s/Keyword s/Any}
                              :optional {s/Keyword s/Any}}
  "Extracts props, all entries, required entries, and optional entries from a Malli `[:map ...]` schema.
   Handles both `[:map opts-map entry ...]` and `[:map entry ...]` forms.
   Returns a map with:
   - `:props` — the opts map (e.g. `{:closed true}`) or `nil`
   - `:entries` — all vector entries (preserves original form)
   - `:required` — non-optional entries keyed by field name (2- or 3-element entries)
   - `:optional` — entries keyed by field name (3-element entries with `{:optional true}`)"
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
   Returns a map of `{key -> entry-vector}`."
  [entries :- [s/Any]]
  (into {} (map (fn [entry] [(first entry) entry]) entries)))
