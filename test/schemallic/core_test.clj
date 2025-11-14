(ns schemallic.core-test
  (:require
   [schemallic.core :refer [schema->malli]]
   [schemallic.helpers.models.malli :as malli]
   [schemallic.helpers.models.schema :as schema]
   [schemallic.others :refer [malli=]]))

;; Primitive types
(schema->malli schema/Str)
(= malli/Str (schema->malli schema/Str))

(schema->malli schema/Int)
(= malli/Int (schema->malli schema/Int))

(schema->malli schema/Num)
(= malli/Num (schema->malli schema/Num))

(schema->malli schema/Bool)
(= malli/Bool (schema->malli schema/Bool))

(schema->malli schema/Symbol)
(= malli/Symbol (schema->malli schema/Symbol))

(schema->malli schema/Keyword)
(= malli/Keyword (schema->malli schema/Keyword))

(schema->malli schema/Uuid)
(= malli/Uuid (schema->malli schema/Uuid))

(schema->malli schema/Any)
(= malli/Any (schema->malli schema/Any))

;; Basic schemas
(schema->malli schema/EnumVal)
(= malli/EnumVal (schema->malli schema/EnumVal))

(schema->malli schema/EqVal)
(= malli/EqVal (schema->malli schema/EqVal))

(schema->malli schema/Maybe)
(= malli/Maybe (schema->malli schema/Maybe))

(schema->malli schema/Conditional)
(= malli/Conditional (schema->malli schema/Conditional))

(schema->malli schema/Set)
(= malli/Set (schema->malli schema/Set))

(schema->malli schema/Vector)
(= malli/Vector (schema->malli schema/Vector))

(schema->malli schema/Tuple)
(= malli/Tuple (schema->malli schema/Tuple))

(schema->malli schema/Map)
(= malli/Map (schema->malli schema/Map))

(schema->malli schema/NestedMap)
(= malli/NestedMap (schema->malli schema/NestedMap))

(schema->malli schema/Fn)
(= malli/Fn (schema->malli schema/Fn))

(schema->malli schema/Regex)
(malli= malli/Regex (schema->malli schema/Regex))

;; Function predicates
(schema->malli schema/CustomFn)
(malli= malli/CustomFn (schema->malli schema/CustomFn))

(schema->malli schema/NumberFn)
(malli= malli/NumberFn (schema->malli schema/NumberFn))

(schema->malli schema/CollectionFn)
(malli= malli/CollectionFn (schema->malli schema/CollectionFn))

;; Nested complex
(schema->malli schema/PersonAge)
(malli= malli/PersonAge (schema->malli schema/PersonAge))

(schema->malli schema/Animal)
(malli= malli/Animal (schema->malli schema/Animal))

(schema->malli schema/Employee)
(malli= malli/Employee (schema->malli schema/Employee))

(schema->malli schema/OrderItem)
(malli= malli/OrderItem (schema->malli schema/OrderItem))

(schema->malli schema/Order)
(malli= malli/Order (schema->malli schema/Order))

(schema->malli schema/Project)
(malli= malli/Project (schema->malli schema/Project))

(schema->malli schema/Grade)
(malli= malli/Grade (schema->malli schema/Grade))

(schema->malli schema/Course)
(malli= malli/Course (schema->malli schema/Course))

(schema->malli schema/Student)
(malli= malli/Student (schema->malli schema/Student))

;; Function complex
(schema->malli schema/ConfigValidator)
(malli= malli/ConfigValidator (schema->malli schema/ConfigValidator))

(schema->malli schema/UserProfile)
(malli= malli/UserProfile (schema->malli schema/UserProfile))

(schema->malli schema/APIEndpoint)
(malli= malli/APIEndpoint (schema->malli schema/APIEndpoint))

(schema->malli schema/GameEntity)
(malli= malli/GameEntity (schema->malli schema/GameEntity))

(schema->malli schema/WorkflowStep)
(malli= malli/WorkflowStep (schema->malli schema/WorkflowStep))

;; Medium complex
(schema->malli schema/Product)
(malli= malli/Product (schema->malli schema/Product))

(schema->malli schema/APIConfig)
(malli= malli/APIConfig (schema->malli schema/APIConfig))

(schema->malli schema/Post)
(malli= malli/Post (schema->malli schema/Post))

(schema->malli schema/Leaderboard)
(malli= malli/Leaderboard (schema->malli schema/Leaderboard))

(schema->malli schema/IoTDevice)
(malli= malli/IoTDevice (schema->malli schema/IoTDevice))

;; Ultra complex
(schema->malli schema/GameCharacter)
(malli= malli/GameCharacter (schema->malli schema/GameCharacter))

(schema->malli schema/Company)
(malli= malli/Company (schema->malli schema/Company))

(schema->malli schema/Experiment)
(malli= malli/Experiment (schema->malli schema/Experiment))