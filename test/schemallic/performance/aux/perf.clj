(ns schemallic.performance.aux.perf)

(def bench
  "Runs f `warmup` times to warm the JIT, then `n` timed runs and returns
   {:mean :p50 :p95 :p99} in milliseconds. Timings are sorted for percentile
   selection; `:mean` is the arithmetic mean of all samples and remains
   outlier-sensitive."
  (fn bench
    ([f n]
     (bench f n 5))
    ([f n warmup]
     (dotimes [_ warmup] (f))
     (let [sorted (->> (range n)
                       (mapv (fn [_]
                               (let [start (System/nanoTime)]
                                 (f)
                                 (/ (- (System/nanoTime) start) 1e6))))
                       sort
                       vec)
           cnt (count sorted)
           percentile (fn [p]
                        (nth sorted (long (* p (dec cnt)))))]
       {:mean (/ (apply + sorted) cnt)
        :p50  (percentile 0.50)
        :p95  (percentile 0.95)
        :p99  (percentile 0.99)}))))

(defn fmt [ms] (format "%.3f" ms))
