(defproject schemallic "0.9.1"
  :description "A semantic bridge between schema.core and malli.core."
  :url "https://github.com/imitelis/schemallic"
  :scm {:url "https://github.com/imitelis/schemallic"}
  :license {:name "Eclipse Public License 1.0"
            :url "https://opensource.org/license/epl-1-0/"}
  :dependencies [[org.clojure/clojure "1.12.4"]
                 [prismatic/schema    "1.4.1"]
                  [metosin/malli       "0.20.0"]
                   [org.clojure/test.check "1.1.1"]
                   [com.gfredericks/test.chuck "0.2.15"]]
  ;; :main schemallic.core
  ;; :aot :all
  :target-path "target/%s"
  :deploy-repositories [["clojars" {:url "https://clojars.org/repo"
                                    :username :env/CLOJARS_USERNAME
                                    :password :env/CLOJARS_PASSWORD}]]
  :uberjar-name "schemallic.jar"
  :repl-options {:init-ns schemallic.core}
  :aliases {"lint"        ["do" ["cljfmt" "check"] ["nsorg"] ["kibit"] ["clj-kondo"]]
            "lint-fix"    ["do" ["cljfmt" "fix"] ["nsorg" "--replace"]]
            "clj-kondo"   ["shell" "clj-kondo" "--lint" "src" "--config-path" ".clj-kondo/config.edn"]
            "eastwood"    ["eastwood"]
            "ancient"     ["ancient" ":all"]
            "checks"      ["test" ":checks"]
            "internals"   ["test" ":internals"]
            "transforms"  ["test" ":transforms"]
            "comparator"  ["test" ":comparator"]
            "converter"   ["test" ":converter"]
            "generator"   ["test" ":generator"]
            "operator"    ["test" ":operator"]
            "unit"        ["test" ":unit"]
            "core"        ["test" ":core"]
            "gen"         ["test" ":gen"]
            "malli"       ["test" ":malli"]
            "ops"         ["test" ":ops"]
            "integration" ["test" ":integration"]
            "performance" ["test" ":performance"]}
  :test-selectors {:checks      (fn [m] (.contains (str (:ns m)) "unit.checks"))
                   :internals   (fn [m] (.contains (str (:ns m)) "unit.internals"))
                   :transforms  (fn [m] (.contains (str (:ns m)) "unit.transforms"))
                   :comparator  (fn [m] (.contains (str (:ns m)) "unit.comparator"))
                   :converter   (fn [m] (.contains (str (:ns m)) "unit.converter"))
                   :generator   (fn [m] (.contains (str (:ns m)) "unit.generator"))
                   :operator    (fn [m] (.contains (str (:ns m)) "unit.operator"))
                   :unit        (fn [m] (.contains (str (:ns m)) "schemallic.unit"))
                   :core        (fn [m] (.contains (str (:ns m)) "integration.schemallic.core"))
                   :gen         (fn [m] (.contains (str (:ns m)) "integration.schemallic.gen"))
                   :malli       (fn [m] (.contains (str (:ns m)) "integration.schemallic.malli"))
                   :ops         (fn [m] (.contains (str (:ns m)) "integration.schemallic.ops")) 
                   :integration (fn [m] (.contains (str (:ns m)) "schemallic.integration"))
                   :performance (fn [m] (.contains (str (:ns m)) "schemallic.performance"))}
  :profiles {:dev {:plugins [[lein-ancient    "0.7.0"]
                             [lein-cljfmt     "0.9.2"]
                             [lein-kibit      "0.1.11"]
                             [lein-nsorg      "0.3.0"]
                             [lein-shell      "0.5.0"]
                             [jonase/eastwood "1.4.3"]]
                   :eastwood {:exclude-linters    [:constant-test
                                                   :def-in-def
                                                   :deprecations
                                                   :unused-ret-vals]}}
              :uberjar {:jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
