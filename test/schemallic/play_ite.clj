(ns schemallic.play-ite
  (:require [schemallic.core :as s]))

(s/def EquipmentSpec
  (s/conditional
   #(= (:category %) :measurement)
   {:category s/Keyword
    :precision s/Num
    :calibration s/Inst}
   #(= (:category %) :computation)
   {:category s/Keyword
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
   :controls (s/maybe {s/Str {:variables #{s/Keyword}
                              (s/optional-key :baseline) s/Num}})})

(s/def ExperimentMetadata
  {:title s/Str
   :researchers [{:name s/Str
                  :institution s/Str
                  :credentials #{(s/enum :phd :masters :postdoc)}}]
   :funding (s/maybe {:source (s/enum :government :private :university)
                      :amount s/Num})})

(def methodology
  {:phases
   [{:name "Preparation"
     :duration 30
     :equipment
     {:beaker {:category :measurement
               :precision 0.01
               :calibration #inst "2025-01-01T00:00:00.000-00:00"}
      :scale  {:category :measurement
               :precision 0.001
               :calibration #inst "2025-01-01T00:00:00.000-00:00"}}
     :procedures
     ["Clean equipment"
      {:steps ["Measure sample" "Record weight"]
       :parameters {:temperature 25
                    :units "grams"
                    :replicates [1.1 1.2 1.3]}}]}
    {:name "Analysis"
     :duration 60
     :equipment
     {:sensor {:category :computation
               :specs {:cpu "Intel i9"
                       :memory 32
                       :storage 1024}}}
     :procedures
     ["Initialize sensor"
      {:steps ["Run analysis" "Collect data"]
       :parameters {:voltage 3.3
                    :mode "auto"
                    :samples [3.1 3.2 3.3]}}]}]
   :controls
   {"temperature-control"
    {:variables #{:temperature}
     :baseline 25}
    "pressure-control"
    {:variables #{:pressure}}}})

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

(s/defn create-experiment :- Experiment
  [id :- s/Str
   methodology :- MethodologySpec]
  {:id id
   :methodology methodology})

(create-experiment
 "exp-001"
 methodology)