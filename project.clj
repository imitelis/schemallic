(defproject schemallic "0.1.0-SNAPSHOT"
  :description "A semantic bridge between schema.core and malli.core."
  :url "http://example.com/FIXME"
  :license {:name "Eclipse Public License 1.0"
            :url "https://opensource.org/license/epl-1-0/"}
  :dependencies [[org.clojure/clojure "1.12.4"]
                 [prismatic/schema    "1.4.1"]
                 [metosin/malli       "0.20.0"]]
  ;; :main schemallic.core
  ;; :aot :all
  :target-path "target/%s"
  :uberjar-name "schemallic.jar"
  :repl-options {:init-ns schemallic.core}
  :aliases {"lint"       ["do" ["cljfmt" "check"] ["nsorg"] ["kibit"] ["clj-kondo"]]
            "lint-fix"   ["do" ["cljfmt" "fix"] ["nsorg" "--replace"]]
            "clj-kondo"  ["shell" "clj-kondo" "--lint" "src" "--config-path" ".clj-kondo/config.edn"]
            "ancient"    ["ancient" ":all"]
            "converter"  ["test" ":converter"]
            "generator"  ["test" ":generator"]
            "helpers"    ["test" ":helpers"]
            "interop"    ["test" ":interop"]
            "validators" ["test" ":validators"]
            "schemallic" ["test" ":schemallic"]}
  :test-selectors {:converter  (fn [m] (.contains (str (:ns m)) "schemallic.converter"))
                   :generator  (fn [m] (.contains (str (:ns m)) "schemallic.generator"))
                   :helpers    (fn [m] (.contains (str (:ns m)) "schemallic.helpers"))
                   :interop    (fn [m] (.contains (str (:ns m)) "schemallic.interop"))
                   :validators (fn [m] (.contains (str (:ns m)) "schemallic.validators"))
                   :schemallic (fn [m] (.contains (str (:ns m)) "schemallic.schemallic"))}
  :profiles {:dev {:plugins [[lein-ancient "0.7.0" :exclusions [org.clojure/clojure]] 
                             [lein-cljfmt "0.9.2"  :exclusions [org.clojure/clojure]]
                             [lein-kibit "0.1.11"  :exclusions [org.clojure/clojure]]
                             [lein-nsorg "0.3.0"   :exclusions [org.clojure/clojure]]
                             [lein-shell "0.5.0"   :exclusions [org.clojure/clojure]]
                             [jonase/eastwood "1.4.3" :exclusions [org.clojure/clojure]]]
                   :eastwood {:exclude-linters    [:unused-ret-vals :constant-test :deprecations]}}
             :uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})