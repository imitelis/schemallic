(ns ^:no-doc schemallic.comparator.function
  "Function comparison by name token.

   Compares predicates heuristically via their compiled class name
   (fn-name-token), so same-named predicates match across namespaces while
   anonymous functions stay permissive. See fns-equal? for the precedence."
  (:require
   [clojure.string :as str]
   [schema.core :as s]
   [schemallic.comparator.debug :refer [debug-mismatch]]
   [schemallic.types.malli :refer [MDebugFn]]))

(s/defn fn-name-token :- (s/maybe s/Str)
  "Extracts a comparable name token from a function's compiled class name,
   or returns nil for anonymous functions.

   ## Examples

   ```clojure
   (fn-name-token even?)
   (fn-name-token #(> % 0))
   ```

   These return `\"even_QMARK_\"` and `nil`, respectively.

   The token is the trailing $-segment of the class name (e.g. even? compiles
   to clojure.core$even_QMARK_), with any compiler dedup suffix (__\\d+) and
   namespace stripped -- so two namespaces defining the same predicate compare
   equal. Anonymous functions compile to fn__\\d+ classes and return nil."
  [f :- s/Any]
  (when (fn? f)
    (let [seg  (last (str/split (.getName (class f)) #"\$"))
          base (str/replace seg #"__\d+$" "")]
      (when-not (or (empty? base)
                    (= base "fn"))
        base))))

(s/defn fns-equal? :- s/Bool
  "Compares two functions by name.

   Precedence:
   - identical objects always compare equal
   - both functions have a name token: equal iff the tokens match
   - either function is anonymous (no name token): permissive equality (true)

   Comparing by name is a heuristic: distinct predicates with the same name
   (e.g. int? redefined in another namespace) compare equal, and anonymous
   predicates cannot be discriminated without behavioral analysis, so they
   remain equal by default."
  [f1       :- s/Any
   f2       :- s/Any
   debug-fn :- MDebugFn]
  (let [n1     (fn-name-token f1)
        n2     (fn-name-token f2)
        result (or (identical? f1 f2)
                   (nil? n1) (nil? n2)
                   (= n1 n2))]
    (if result
      true
      (debug-mismatch debug-fn "Function mismatch:" f1 f2))))
