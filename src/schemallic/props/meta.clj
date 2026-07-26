(ns ^:no-doc schemallic.props.meta)

(def source-location-keys
  "Metadata keys added by the Clojure reader that are NOT schemallic props."
  #{:line :column :end-line :end-column :file :source})
