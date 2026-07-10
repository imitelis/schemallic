(ns schemallic.transforms.schema
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SPrimEnum ValidRes]]))

(s/defn primitive->type :- ValidRes
  "Maps schema.core primitive types to Malli schemas.
     
   Converts schema.core types like s/Int or s/Str to [:int] [:string] etc.
   Returns nil for unrecognized schema types.
   
   Notes: 
    - s/Inst does not have a direct Malli equivalent, so we return the raw predicate inst? for it.
    - s/eq is a marker keyword in schema.core, so we return :eq to indicate equality checks."
  [s :- SPrimEnum]
  (cond
    (= s s/Str)     [:string]
    (= s s/Int)     [:int]
    (= s s/Num)     [:float]
    (= s s/Bool)    [:boolean]
    (= s s/Keyword) [:keyword]
    (= s s/Symbol)  [:symbol]
    (= s s/Uuid)    [:uuid]
    (= s s/Inst)    inst?
    (= s s/eq)      :eq
    (= s s/Any)     [:any]
    :else           nil))
