(ns schemallic.fixtures.fn-schemas.malli)

;; single-arity fn schemas
(def int->str       [:-> :int :string])
(def str+int->bool  [:-> :string :int :boolean])
(def str->str       [:-> :string :string])
(def int+int->int   [:-> :int :int :int])
(def bool->keyword  [:-> :boolean :keyword])

;; multi-arity fn schemas
(def multi-str-str  [:function [:-> :string :string] [:-> :string :int :string]])
(def multi-int-int  [:function [:-> :int :int :int] [:-> :string :string]])
