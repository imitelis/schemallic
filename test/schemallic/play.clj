(ns schemallic.play
  (:require
   [schema.core :as s]
   [schemallic.core :refer [schema->malli]]
   [schemallic.others :refer [malli=]]
   [malli.core :as m]))

(require '[malli.core :as m])

;; --- Define schema ---
(def APIConfig {:service_name (s/eq "user-service")
                :version #"v\d+\.\d+\.\d+"
                :endpoints {s/Keyword {:method (s/enum :GET :POST :PUT :DELETE)
                                       :path s/Str
                                       :auth_required s/Bool
                                       :rate_limit (s/maybe s/Int)
                                       :validator_fn (s/conditional
                                                      fn? fn?
                                                      string? string?)}}
                :databases [(s/conditional
                             #(= (:type %) :postgres) {:host s/Str
                                                       :port (s/eq 5432)
                                                       :ssl_mode (s/enum :require :prefer :disable)}
                             #(= (:type %) :redis) {:host s/Str
                                                    :port (s/eq 6379)
                                                    :cluster s/Bool})]
                :features #{(s/enum :logging :metrics :tracing :caching)}
                :environment (s/eq :production)})

;; --- Convert schema to Malli ---
(def mSchema (schema->malli APIConfig))

(schema->malli (s/conditional
                fn? fn?
                nil? (s/eq nil)))

(def api-config
  {:service_name "user-service"
   :version "v1.2.3"
   :endpoints {:users {:method :GET
                       :path "/users"
                       :auth_required true
                       :rate_limit 100
                       :validator_fn (fn [x] true)}
               :login {:method :POST
                       :path "/login"
                       :auth_required false
                       :rate_limit nil
                       :validator_fn nil}}
   :databases [{:host "db1.example.com"
                :port 5432
                :ssl_mode :require}
               {:host "redis.example.com"
                :port 6379
                :cluster true}]
   :features #{:logging :metrics :tracing}
   :environment :production})

(m/validate mSchema api-config)