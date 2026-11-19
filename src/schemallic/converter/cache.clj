(ns ^:no-doc schemallic.converter.cache
  "Identity-keyed bounded cache primitives for memoizing schema conversion.

   Schemas are immutable but may carry metadata, so lookups key on object
   identity rather than structural equality: two structurally equal but
   distinct schemas can convert differently. Results are stored under an
   IdentityKey wrapper in a bounded map so dynamically generated schemas
   cannot leak memory indefinitely.")

(deftype ^:private IdentityKey [^Object value]
  Object
  (hashCode [_] (System/identityHashCode value))
  (equals [_ other]
    (and (instance? IdentityKey other)
         (identical? value (.-value ^IdentityKey other)))))

(defn identity-key
  "Wraps value in an IdentityKey. Factory fn, since the deftype class is not
   resolvable across namespaces under dynamic (non-AOT) loading."
  [value]
  (IdentityKey. value))

(def max-cache-size
  "Maximum number of entries before store! evicts half the cache."
  1024)

(defn new-cache
  "Returns an empty identity-keyed cache (an atom holding a bounded map)."
  []
  (atom {}))

(defn lookup
  "Returns the cached result for value by identity, or nil when absent or cached as nil."
  [cache value]
  (get @cache (identity-key value)))

(defn cached?
  "Returns true when value has an entry in cache, even if the result is nil or false."
  [cache value]
  (contains? @cache (identity-key value)))

(defn store!
  "Stores result under value's identity, evicting half the entries when the
   cache reaches max-cache-size. Returns result."
  [cache value result]
  (let [k (identity-key value)]
    (swap! cache
           (fn [m]
             (if (and (>= (count m) max-cache-size)
                      (not (contains? m k)))
               (assoc (into {} (take (quot max-cache-size 2) m)) k result)
               (assoc m k result))))
    result))

(defn cached
  "Returns the cached result for value by identity, computing it with f and
   storing it on a miss. Nil and false results are cached. Failures of f are
   not cached."
  [cache f value]
  (if (cached? cache value)
    (lookup cache value)
    (store! cache value (f value))))
