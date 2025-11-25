(ns schemallic.fixtures.data.core
  (:require
   [schemallic.fixtures.data.invalid :as i]
   [schemallic.fixtures.data.valid :as v]
   [schemallic.fixtures.models.schema :as s]))

(def data-sample
  [;; Primitive types
   ["PrimStr" s/PrimStr v/prim-str i/prim-str]
   ["PrimInt" s/PrimInt v/prim-int i/prim-int]
   ["PrimNum" s/PrimNum v/prim-num i/prim-num]
   ["PrimBool" s/PrimBool v/prim-bool i/prim-bool]
   ["PrimSymbol" s/PrimSymbol v/prim-symbol i/prim-symbol]
   ["PrimKeyword" s/PrimKeyword v/prim-keyword i/prim-keyword]
   ["PrimUuid" s/PrimUuid v/prim-uuid i/prim-uuid]
   ;; ["PrimAny" s/PrimAny v/prim-any i/prim-any] ;; <- cannot invalidate any!
   ;; Basic schemas
   ["EnumVal" s/EnumVal v/enum-val i/enum-val]
   ["EqVal" s/EqVal v/eq-val i/eq-val]
   ["MaybeVal" s/MaybeVal v/maybe-val i/maybe-val]
   ["ConditionalVal" s/ConditionalVal v/conditional-val i/conditional-val]
   ["SetVal" s/SetVal v/set-val i/set-val]
   ["VectorVal" s/VectorVal v/vector-val i/vector-val]
   ["TupleVal" s/TupleVal v/tuple-val i/tuple-val]
   ["MapVal" s/MapVal v/map-val i/map-val]
   ["NestedMapVal" s/NestedMapVal v/nested-map-val i/nested-map-val]
   ["MapOfVal" s/MapOfVal v/map-of-val i/map-of-val]
   ["NestedMapOfVal" s/NestedMapOfVal v/nested-map-of-val i/nested-map-of-val]
   ["FnVal" s/FnVal v/fn-val i/fn-val]
   ["RegexVal" s/RegexVal v/regex-val i/regex-val]
   ;; Literal schemas
   ["LitString" s/LitString v/lit-string i/lit-string]
   ["LitNumber" s/LitNumber v/lit-number i/lit-number]
   ["LitBoolean" s/LitBoolean v/lit-boolean i/lit-boolean]
   ["LitKeyword" s/LitKeyword v/lit-keyword i/lit-keyword]
   ["LitSymbol" s/LitSymbol v/lit-symbol i/lit-symbol]
   ["LitUuid" s/LitUuid v/lit-uuid i/lit-uuid]
   ["LitInst" s/LitInst v/lit-inst i/lit-inst]
   ["LitInstDate" s/LitInstDate v/lit-inst-date i/lit-inst-date]
   ["LitInstDateTime" s/LitInstDateTime v/lit-inst-date-time i/lit-inst-date-time]
   ["LitNil" s/LitNil v/lit-nil i/lit-nil]
   ["LitVector" s/LitVector v/lit-vector i/lit-vector]
   ["LitSet" s/LitSet v/lit-set i/lit-set]
   ["LitMap" s/LitMap v/lit-map i/lit-map]
   ["LitEmptyVector" s/LitEmptyVector v/lit-empty-vector i/lit-empty-vector]
   ["LitEmptySet" s/LitEmptySet v/lit-empty-set i/lit-empty-set]
   ["LitEmptyMap" s/LitEmptyMap v/lit-empty-map i/lit-empty-map]
   ;; Mixed literals
   ["LitMixedMap" s/LitMixedMap v/lit-mixed-map i/lit-mixed-map]
   ["LitMixedVector" s/LitMixedVector v/lit-mixed-vector i/lit-mixed-vector]
   ["LitMixedSet" s/LitMixedSet v/lit-mixed-set i/lit-mixed-set]
   ["LitMixedTuple" s/LitMixedTuple v/lit-mixed-tuple i/lit-mixed-tuple]
   ;; Nested literals 
   ["LitConfig" s/LitConfig v/lit-config i/lit-config]
   ["LitDbConnection" s/LitDbConnection v/lit-db-connection i/lit-db-connection]
   ["LitJsonLike" s/LitJsonLike v/lit-json-like i/lit-json-like]
   ;; Definite basic
   ["DefUserRole" s/DefUserRole v/def-user-role i/def-user-role]
   ["DefApiConfig" s/DefApiConfig v/def-api-config i/def-api-config]
   ["DefDatabaseConnection" s/DefDatabaseConnection v/def-database-connection i/def-database-connection]
   ["DefGameSettings" s/DefGameSettings v/def-game-settings i/def-game-settings]
   ["DefPaymentMethod" s/DefPaymentMethod v/def-payment-method i/def-payment-method]
   ;; Definite nested
   ["DefDockerConfig" s/DefDockerConfig v/def-docker-config i/def-docker-config]
   ["DefCloudFunction" s/DefCloudFunction v/def-cloud-function i/def-cloud-function]
   ["DefKubernetesDeployment" s/DefKubernetesDeployment v/def-kubernetes-deployment i/def-kubernetes-deployment]
   ;; Function predicates
   ["FnCustom" s/FnCustom v/fn-custom i/fn-custom]
   ["FnNumber" s/FnNumber v/fn-number i/fn-number]
   ["FnCollection" s/FnCollection v/fn-collection i/fn-collection]
   ;; Nested complex
   ["PersonAge" s/PersonAge v/person-age i/person-age]
   ["Animal" s/Animal v/animal i/animal]
   ["Employee" s/Employee v/employee i/employee]
   ["OrderItem" s/OrderItem v/order-item i/order-item]
   ["Order" s/Order v/order i/order]
   ["Project" s/Project v/project i/project]
   ["Grade" s/Grade v/grade i/grade]
   ["Course" s/Course v/course i/course]
   ["Student" s/Student v/student i/student]
   ;; Function complex
   ["ConfigValidator" s/ConfigValidator v/config-validator i/config-validator]
   ["UserProfile" s/UserProfile v/user-profile i/user-profile]
   ["APIEndpoint" s/APIEndpoint v/api-endpoint i/api-endpoint]
   ["GameEntity" s/GameEntity v/game-entity i/game-entity]
   ["WorkflowStep" s/WorkflowStep v/workflow-step i/workflow-step]
   ;; Medium complex
   ["Product" s/Product v/product i/product]
   ["APIConfig" s/APIConfig v/api-config i/api-config]
   ["Post" s/Post v/post i/post]
   ["Leaderboard" s/Leaderboard v/leaderboard i/leaderboard]
   ["IoTDevice" s/IoTDevice v/iot-device i/iot-device]
   ;; Ultra complex
   ["GameCharacter" s/GameCharacter v/game-character i/game-character]
   ["Company" s/Company v/company i/company]
   ["Experiment" s/Experiment v/experiment i/experiment]])