(ns schemallic.performance.aux.config)

(def gen-configs
  "Thresholds are per-config rather than a single hardcoded value: random
   schema/EDN content and wall-clock timing vary run to run, so each size/depth
   gets a generous ceiling (~2-4x the measured p99) that absorbs load while
   still catching genuine order-of-magnitude regressions."
  [["3x1"    3   1  100  10   50]
   ["5x2"    5   2   50  10  100]
   ["5x3"    5   3   30  10  250]
   ["8x3"    8   3   20  10  400]])

(def gen-schema-deep-configs
  "Deep-shape coverage for schema generation only -- deep EDN generation is
   exponentially more expensive and has its own budget elsewhere. Thresholds
   are generous (~4-8x observed single-call time); these guard against
   order-of-magnitude regressions on tall schemas."
  [["5x5"    5   5   10   2  200]
   ["3x10"   3  10   10   2  100]])

(def conversion-configs
  "Thresholds (ms) for schema->malli over generated schemas. Same
   [label n d iters warmup threshold] format as gen-configs, but tighter
   because conversion is deterministic per schema (no content randomness)."
  [["3x1"    3   1  100  10   10]
   ["5x2"    5   2   50  10   20]
   ["5x3"    5   3   30  10   50]
   ["8x3"    8   3   20  10  100]])
