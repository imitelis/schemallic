(ns schemallic.transforms.numeric
  "Numeric constraint props to Malli schema helpers.
    
   Provides digit-count and decimal-places-count for counting significant
   digits in a number, ignoring sign, exponent, decimal point, BigDecimal
   suffix, and leading/trailing zeros (pydantic max_digits semantics)."
  (:require
   [clojure.string :as str]
   [schema.core :as s]))

(s/defn digits->count :- s/Int
  "Count significant digits in a number, ignoring sign, exponent, decimal
   point, BigDecimal suffix, and leading/trailing zeros (pydantic max_digits
   semantics): 100 -> 1, 0.001 -> 1, 1.50 -> 2, -12.34 -> 4."
  [x :- s/Num]
  (let [s (-> (str x)
              (str/replace #"[eE].*$" "")
              (str/replace #"[Mm]$" "")
              (str/replace #"-" "")
              (str/replace #"\." ""))
        stripped (str/replace s #"^(0+)(?=[1-9])|0+$" "")]
    (if (str/blank? stripped) 1 (count stripped))))

(s/defn decimals->count :- s/Int
  "Count significant digits after the decimal point in a number, ignoring
   sign, exponent and trailing fractional zeros: 1.5 -> 1, 0.0005 -> 4,
   100 -> 0, -12.345 -> 3, 1.5E10 -> 0."
  [x :- s/Num]
  (let [s (str/replace (str x) #"[Mm]$" "")
        [mantissa exp] (if-let [[_ m e] (re-matches #"(.+)[eE]([+-]?\d+)" s)]
                         [m (Integer/parseInt e)]
                         [s 0])
        frac (or (second (str/split mantissa #"\.")) "")
        frac (str/replace frac #"0+$" "")]
    (max 0 (- (count frac) exp))))

