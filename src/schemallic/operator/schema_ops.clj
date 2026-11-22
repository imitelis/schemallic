(ns ^:no-doc schemallic.operator.schema-ops
  "Schema operations over Malli forms, shared by the operator API.

   extend-map-schema adds new keys without overwriting existing ones, and
   patch-schema layers m2's structure onto m1. patch-map-entry patches a
   single [:map ...] entry."
  (:require
   [schema.core :as s]
   [schemallic.checks.malli :refer [both-maps?]]
   [schemallic.operator.parsers :refer [entry-by-key parse-map-entries]]
   [schemallic.types.malli :refer [MObject]]))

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
