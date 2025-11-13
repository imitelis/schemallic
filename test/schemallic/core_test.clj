(ns schemallic.core-test
  (:require
   [schemallic.core :refer [schema->malli]]
   [schemallic.utils :refer [malli=]]
   [schemallic.helpers.models.schema :as schema]
   [schemallic.helpers.models.malli :as malli]))

;; Primitive type tests
(schema->malli schema/Str)
(= malli/Str (schema->malli schema/Str))

(schema->malli schema/Int)
(= malli/Int (schema->malli schema/Int))

(schema->malli schema/Num)
(= malli/Num (schema->malli schema/Num))

(schema->malli schema/Bool)
(= malli/Bool (schema->malli schema/Bool))

(schema->malli schema/Keyword)
(= malli/Keyword (schema->malli schema/Keyword))

(schema->malli schema/Uuid)
(= malli/Uuid (schema->malli schema/Uuid))

(schema->malli schema/Any)
(= malli/Any (schema->malli schema/Any))

;; Enum test
(schema->malli schema/Enum)
(= malli/Enum (schema->malli schema/Enum))

;; Eq test
(schema->malli schema/EqVal)
(= malli/EqVal (schema->malli schema/EqVal))

;; Maybe test
(schema->malli schema/Maybe)
(= malli/Maybe (schema->malli schema/Maybe))

;; Conditional test
(schema->malli schema/Conditional)
(= malli/Conditional (schema->malli schema/Conditional))

;; Set test
(schema->malli schema/Set)
(= malli/Set (schema->malli schema/Set))

;; Vector test - single element
(schema->malli schema/Vector)
(= malli/Vector (schema->malli schema/Vector))

;; Vector test - tuple
(schema->malli schema/Tuple)
(= malli/Tuple (schema->malli schema/Tuple))

;; Map test - simple
(schema->malli schema/Map)
(= malli/Map (schema->malli schema/Map))

;; Map test - nested
(schema->malli schema/NestedMap)
(= malli/NestedMap (schema->malli schema/NestedMap))

;; Function predicate test
(schema->malli schema/Fn)
(= malli/Fn (schema->malli schema/Fn))

;; Regex test
(schema->malli schema/Regex)
(malli= malli/Regex (schema->malli schema/Regex))

;; Complex nested structures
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

;; Medium complexity examples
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

;; Ultra complex examples
(schema->malli schema/GameCharacter)
(malli= malli/GameCharacter (schema->malli schema/GameCharacter))

(schema->malli schema/Company)
(malli= malli/Company (schema->malli schema/Company))

(schema->malli schema/Experiment)
(malli= malli/Experiment (schema->malli schema/Experiment))