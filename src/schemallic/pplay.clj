(ns schemallic.pplay
  (:require
   [clojure.data :as data]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen :refer [generatable?
                                                      seed-preserved?]]
   [schemallic.operator.core :refer [malli-patch]]))

#_(s/def my-var "doc" :- 42 s/Int)

(s/defn my-fn :- s/Int
  ([x :- s/Int] x)
  ([x :- s/Int, y :- s/Int] (+ x y)))

(my-fn 5)

(my-fn 3 5)

(s/def HOli {:id s/Int :name s/Str})

;; EXP SCHEMA
(s/def ExperimentMetadata
  {:title s/Str
   :researchers [{:name s/Str
                  :institution s/Str
                  :credentials #{(s/enum :phd :masters :postdoc)}}]
   :funding (s/maybe {:source (s/enum :government :private :university)
                      :amount s/Num})})

(s/def EquipmentSpec
  (s/conditional
   #(= (:category %) :measurement) {:category s/Keyword
                                    :precision s/Num
                                    :calibration s/Inst}
   #(= (:category %) :computation) {:category s/Keyword
                                    :specs {:cpu s/Str
                                            :memory s/Int
                                            :storage s/Int}}))

(s/def ProcedureSpec
  (s/conditional
   string? s/Str
   map? {:steps [s/Str]
         :parameters {s/Keyword (s/conditional
                                 number? s/Num
                                 string? s/Str
                                 coll? [s/Num])}}))

(s/def PhaseSpec
  {:name s/Str
   :duration s/Int
   :equipment {s/Keyword EquipmentSpec}
   :procedures [ProcedureSpec]})

(s/def MethodologySpec
  {:phases [PhaseSpec]
   :controls (s/maybe {s/Str {:variables #{s/Keyword}}})})

(s/def DatasetSpec
  {:format (s/enum :csv :json :xml)
   :size s/Int
   :analysis (s/maybe {:method s/Str
                       :confidence s/Num
                       :p_value (s/maybe s/Num)})})

(s/def ResultsSpec
  {s/Str {:datasets [DatasetSpec]
          :visualizations (s/maybe {s/Keyword {:type (s/enum :chart :graph :heatmap)
                                               :data_points s/Int}})}})

(s/def Experiment
  {:id s/Str
   :metadata ExperimentMetadata
   :methodology MethodologySpec
   :results ResultsSpec})

(def vexperiment
  {:id "EXP-2024-001"
   :metadata {:title "Climate Change Study"
              :researchers [{:name "Dr. Smith"
                             :institution "University of Science"
                             :credentials #{:phd}}]
              :funding {:source :government
                        :amount 500000.0}}
   :methodology {:phases [{:name "Data Collection"
                           :duration 90
                           :equipment {:sensor1 {:category :measurement
                                                 :precision 0.01
                                                 :calibration #inst "2024-01-01T00:00:00Z"}
                                       :computer1 {:category :computation
                                                   :specs {:cpu "Intel i7"
                                                           :memory 32
                                                           :storage 1000}}}
                           :procedures ["Collect samples"
                                        {:steps ["Step 1" "Step 2"]
                                         :parameters {:temp 25.0
                                                      :humidity "60%"
                                                      :readings [1.0 2.0 3.0]}}]}]
                 :controls {"Control Group A" {:variables #{:temperature :pressure}}}}
   :results {"Dataset1" {:datasets [{:format :csv
                                     :size 1000000
                                     :analysis {:method "Statistical Analysis"
                                                :confidence 0.95
                                                :p_value 0.03}}]
                         :visualizations {:chart1 {:type :graph
                                                   :data_points 1000}}}}})

;; ...existing code...

#_((def malli-schema (schema->malli Experiment))

   (generatable? malli-schema)

   (def generated (g/gen-data Experiment vexperiment))

   generated

   (seed-preserved? vexperiment generated)

   ;; Compare top-level keys
   (data/diff vexperiment generated)

   ;; Check specific nested parts that are likely to drift
   (get-in generated [:metadata])
   (get-in generated [:methodology :phases 0 :equipment])
   (get-in generated [:methodology :phases 0 :procedures])
   (get-in generated [:results])

   ;; How many datasets?
   (count (get-in generated [:results "Dataset1" :datasets]))
   ;; => probably random each run

   ;; Are they all identical?
   (apply = (get-in generated [:results "Dataset1" :datasets]))
   ;; => true confirms the seed item is being used as template for ALL generated items

   ;; What does schema->malli produce for the seed?
   (def seed-malli (schema->malli vexperiment))

   ;; Check if it's even a :vector for datasets
   (first seed-malli)
   seed-malli

   (malli-patch
    [:map [:name :string] [:age :int] [:email :string]]
    [:map [:name [:= "John"]] [:age [:= 30]]]))
