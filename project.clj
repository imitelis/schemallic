(defproject schemallic "0.1.0-SNAPSHOT"
  :description "FIXME: write description"
  :url "http://example.com/FIXME"
  :license {:name "Eclipse Public License 1.0"
            :url "https://opensource.org/license/epl-1-0/"}
  :dependencies [[org.clojure/clojure "1.11.1"]
                 [prismatic/schema    "1.4.1"]
                 [metosin/malli       "0.17.0"]]
  :main schemallic.core
  :aot :all
  :target-path "target/%s"
  :uberjar-name "schemallic.jar"
  :repl-options {:init-ns schemallic.core}
  :aliases {"types"         ["test" ":types-test"]
            "interop"       ["test" ":interop-test"]
            "schemallic"    ["test" ":schemallic-test"]
            "lint"          ["do" ["cljfmt" "check"] ["nsorg"] ["kibit"] ["clj-kondo"]]
            "lint-fix"      ["do" ["cljfmt" "fix"] ["nsorg" "--replace"]]
            "clj-kondo"     ["shell" "clj-kondo" "--lint" "src" "--config-path" ".clj-kondo/config.edn"]}
  :test-selectors {:types-test      (fn [f] (re-matches #"^types(\.|$).*" (str (:ns f))))
                   :interop-test    (fn [f] (re-matches #"^interop(\.|$).*" (str (:ns f))))
                   :schemallic-test (fn [f] (re-matches #"^schemallic(\.|$).*" (str (:ns f))))}
  :plugins [[lein-shell "0.5.0"  :exclusions [org.clojure/clojure]]
            [lein-kibit "0.1.8"  :exclusions [org.clojure/clojure]]
            [lein-nsorg "0.3.0"  :exclusions [org.clojure/clojure]]
            [lein-cljfmt "0.6.4" :exclusions [org.clojure/clojure]]]
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})