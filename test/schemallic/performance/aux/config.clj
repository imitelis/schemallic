(ns schemallic.performance.aux.config)

(def gen-configs
  [["3x1"    3   1  100  10   20]
   ["5x2"    5   2   50  10   50]
   ["5x3"    5   3   30  10  100]
   ["8x3"    8   3   20  10  200]])

(def conversion-configs
  [["3x1"    3   1  100  10   10]
   ["5x2"    5   2   50  10   20]
   ["5x3"    5   3   30  10   50]
   ["8x3"    8   3   20  10  100]])

(def validate-configs
  [["3x1"    3   1  200  10   10]
   ["5x2"    5   2  100  10   30]
   ["5x3"    5   3   50  10   80]])

(def ops-configs
  [["3x1"    3   1  100  10   10]
   ["5x2"    5   2   50  10   30]
   ["5x3"    5   3   30  10   80]])

(def e2e-configs
  [["3x1"    3   1  100  10   20]
   ["5x2"    5   2   50  10   50]
   ["5x3"    5   3   30  10  150]])
