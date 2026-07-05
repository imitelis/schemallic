(ns schemallic.fixtures.helpers.functions)

(defn api-handler
  []
  "ok")

(defn valid-product?
  []
  true)

(def endpoint-validator
  (with-meta
    (fn [_input] true)
    {:schema :ok}))

(defn endpoint-handler
  []
  {:status 200})

(defn endpoint-middleware
  [h]
  h)

(defn endpoint-auth
  []
  true)

(def two-arg-fn
  (with-meta
    (fn [a b] {:a a :b b})
    {:arglists '([a b])}))

(def arity-1-fn
  (with-meta
    (fn [x] x)
    {:arglists '([x])}))

(defn identity-fn
  [x]
  x)
