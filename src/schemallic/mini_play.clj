(ns schemallic.mini-play
  (:require
   [schema.core :as s]
   [schemallic.checks.malli :refer [literal-collection?]]
   [schemallic.checks.schema :refer [atomic-value? single-element-set?
                                     valid-schema-vector?]]
   [schemallic.converter.helpers :refer [map-of-schema?]]
   [schemallic.transform.malli :refer [literal->malli]]))

;; Test the specific case:
(def test-set #{s/Bool s/Uuid s/Inst})

(single-element-set? test-set)     ; Should be false
(valid-schema-vector? test-set)    ; Should be false  
(map-of-schema? test-set)
; Should be false
(map? test-set)                    ; Should be false
;; So it SHOULD go to literal->malli

;; Test literal->malli directly:
(literal->malli test-set)          ; Does this throw?

;; Test with the actual fixture:
(require '[schemallic.fixtures.failures.schema :as f])
(require '[schema.core :as s])

f/MixedTypeSetVal                    ; Should be #{s/Bool s/Uuid s/Inst}
(literal->malli f/MixedTypeSetVal)   ; Should throw!

;; Compare:
(type s/Bool)                        ; Schema object
(type java.lang.Boolean)             ; Java class

;; This should work (Java classes → Malli):
(literal->malli #{java.lang.String})  ; [:= #{...}]

;; This should THROW (Schema objects):
(literal->malli #{s/Str s/Int})                         ; Exception!
(literal->malli #{s/Bool s/Uuid s/Inst})               ; Exception!

;; Add to your mini_play.clj:

;; 1. Check what MixedTypeSetVal actually contains:
(println "MixedTypeSetVal contents:" f/MixedTypeSetVal)
(println "Element types:" (map type f/MixedTypeSetVal))

;; 2. Test each condition in literal->malli manually:
(let [v f/MixedTypeSetVal]
  (println "atomic-value?" (atomic-value? v))
  (println "set?" (set? v))
  (println "contains schema primitives?"
           (some #(or (= % s/Bool) (= % s/Uuid) (= % s/Inst) (= % s/Str)
                      (= % s/Int) (= % s/Keyword) (= % s/Symbol) (= % s/Any)) v))
  (println "contains schema objects?"
           (some #(instance? schema.core.Schema %) v))
  (println "literal-collection?" (literal-collection? v)))

;; 3. Check what s/Bool actually is:
(println "s/Bool =" s/Bool)
(println "s/Bool type =" (type s/Bool))
(println "s/Bool = java.lang.Boolean?" (= s/Bool java.lang.Boolean))

;; 4. Test the equality check:
(println "Set contains s/Bool?" (contains? f/MixedTypeSetVal s/Bool))
(println "Some = s/Bool?" (some #(= % s/Bool) f/MixedTypeSetVal))

