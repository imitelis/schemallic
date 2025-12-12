(ns schemallic.utils.functions)

(defn api-handler [] "ok")

(defn valid-product? [] true)

(def endpoint-validator
  (with-meta
    (fn [_] true)
    {:schema :ok}))

(def endpoint-handler (fn [_] {:status 200}))

(def endpoint-middleware (fn [h] h))

(def endpoint-auth (fn [_] true))

(def two-arg-fn
  (with-meta
    (fn [a b] {:a a :b b})
    {:arglists '([a b])}))

(def arity-1-fn
  (with-meta
    (fn [x] x)
    {:arglists '([x])}))

(def input-fn (fn [x] x))