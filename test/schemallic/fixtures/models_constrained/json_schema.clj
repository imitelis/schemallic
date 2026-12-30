(ns schemallic.fixtures.models-constrained.json-schema
  "Expected JSON Schema keywords for constrained fixture properties,
   keyed by model label then property name.")

(def expected-keywords
  {"SimpleAge"            {:score {:exclusiveMinimum 0}}
   "SimpleString"         {:username {:minLength 3 :maxLength 12}
                           :code {:pattern some?}
                           :file {:pattern some?}}
   "SimpleNumeric"        {:temp {:exclusiveMinimum -50 :exclusiveMaximum 100}
                           :offset {:exclusiveMaximum 0}
                           :count {:multipleOf 10}}
   "SimpleBounds"         {:lower {:minimum 10 :maximum 100}
                           :upper {:minimum 0 :maximum 90}}
   "SimpleFormats"        {:code {:pattern some?}
                           :date {:format "date"}
                           :request-id {:pattern some?}}
   "MediumProduct"        {:name {:minLength 1 :maxLength 100}
                           :price {:type "number" :exclusiveMinimum 0}
                           :discount {:type "number" :minimum 0 :maximum 1}
                           :tags {:minItems 1 :maxItems 5 :uniqueItems true}}
   "MediumUser"           {:notes {:maxLength 200}
                           :placeholder {:maxLength 0}}
   "MediumTupleConstraints" {:bounded {:minItems 2 :maxItems 2}}
   "MediumMapConstraints"   {:limited {:minItems 1 :maxItems 3}}
   "MediumUniqueness"     {:ids {:minItems 1 :uniqueItems true}
                           :roles {:uniqueItems true}}
   "ComplexUserProfile"   {:score {:exclusiveMinimum 0 :multipleOf 2}}
   "ComplexGameCharacter" {:inventory {:minItems 1 :uniqueItems true}
                           :created {:type "string" :format "date-time"}}
   "ComplexOrder"         {:total {:type "number" :exclusiveMinimum 0}}})
