(ns hooks.schemallic.core
  (:require [clj-kondo.hooks-api :as api]))

(defn- meaningful? [node]
  (not (contains? #{:whitespace :newline :comma} (api/tag node))))

(defn- schema-separator? [node]
  (try (= :- (api/sexpr node))
       (catch Exception _ false)))

(defn- strip-schema-args [args-node]
  (when args-node
    (let [children (filter meaningful? (:children args-node))
          stripped (loop [nodes children result []]
                     (cond
                       (empty? nodes) result
                       (schema-separator? (first nodes))
                       (recur (drop 2 nodes) result)
                       :else
                       (recur (rest nodes) (conj result (first nodes)))))]
      (api/vector-node stripped))))

(defn- strip-as-binding
  "Strip :as sym from a map or vector destructuring node so clj-kondo
   doesn't complain about unused bindings."
  [node]
  (if (= :map (api/tag node))
    (let [children (:children node)
          filtered (loop [nodes children result []]
                     (cond
                       (empty? nodes) result
                       ;; :as <sym> — skip both nodes
                       (and (= :token (api/tag (first nodes)))
                            (= :as (api/sexpr (first nodes)))
                            (second nodes))
                       (recur (drop 2 nodes) result)
                       :else
                       (recur (rest nodes) (conj result (first nodes)))))]
      (api/map-node filtered))
    node))

(defn- strip-arity-node [list-node]
  (let [children (:children list-node)
        new-children (map (fn [n]
                            (cond
                              (= :vector (api/tag n))
                              (strip-schema-args n)
                              (= :map (api/tag n))
                              (strip-as-binding n)
                              :else n))
                          children)]
    (api/list-node new-children)))

#_{:clojure-lsp/ignore [:clojure-lsp/unused-public-var]}
(defn def-hook [{:keys [node]}]
  (let [[_ var-name & rest-args] (:children node)
        meaningful-rest (filter meaningful? rest-args)
        ;; strip optional docstring
        meaningful-rest (if (= :token (api/tag (first meaningful-rest)))
                          (let [v (api/sexpr (first meaningful-rest))]
                            (if (string? v) (rest meaningful-rest) meaningful-rest))
                          meaningful-rest)
        ;; strip :- Type
        meaningful-rest (if (schema-separator? (first meaningful-rest))
                          (drop 2 meaningful-rest)
                          meaningful-rest)
        value-node (first meaningful-rest)
        new-node (api/list-node
                  (list (api/token-node 'def)
                        var-name
                        value-node))]
    {:node new-node}))

#_{:clojure-lsp/ignore [:clojure-lsp/unused-public-var]}
(defn defn-hook [{:keys [node]}]
  (let [[_ fn-name & rest-args] (:children node)
        meaningful-rest (vec (filter meaningful? rest-args))
        ;; Extract optional docstring (first string after fn name)
        [docstring rest-after-doc] (if (and (not (empty? meaningful-rest))
                                            (= :token (api/tag (first meaningful-rest)))
                                            (string? (api/sexpr (first meaningful-rest))))
                                     [(api/sexpr (first meaningful-rest)) (rest meaningful-rest)]
                                     [nil meaningful-rest])
        ;; Check for return type on function name: (defn name :- ReturnType ...)
        [return-type] (if (schema-separator? (first rest-after-doc))
                         [(second rest-after-doc)]
                         [nil])
        rest-args (if (schema-separator? (first rest-after-doc))
                    (vec (filter meaningful? (drop 2 rest-after-doc)))
                    (vec (filter meaningful? rest-after-doc)))
        new-rest (vec (map (fn [n]
                             (cond
                               (= :vector (api/tag n))
                               (strip-schema-args n)
                               (= :list (api/tag n))
                               (strip-arity-node n)
                               :else n))
                           rest-args))
        ;; Preserve return type as metadata on fn name for potential custom linters
        fn-name-with-meta (if return-type
                            (assoc fn-name :meta {:schemallic/return-type return-type})
                            fn-name)
        ;; Build node: (defn name "docstring"? [args] body...)
        children (vec (concat [(api/token-node 'defn) fn-name-with-meta]
                              (when docstring [(api/token-node docstring)])
                              new-rest))
        new-node (api/list-node children)]
    {:node new-node}))
