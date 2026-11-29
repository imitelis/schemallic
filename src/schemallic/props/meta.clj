(ns ^:no-doc schemallic.props.meta
  "Metadata bookkeeping keys.

   Reader location keys and the internal `:schemallic/...` carriers that are
   stripped from `^:prop` metadata when resolving user constraints.")

(def ^:private source-location-keys
  "Metadata keys added by the Clojure reader that are NOT schemallic props."
  #{:line :column :end-line :end-column :file :source})

(def meta-noise-keys
  "Metadata keys that are NOT user constraints and are stripped when resolving
   props: reader location keys (`:line`, `:column`, ...) plus the two internal
   carriers schemallic uses to transport `^{}` from macro time to conversion
   (`:schemallic/entry-meta` and `:schemallic/element-meta`)."
  (into source-location-keys [:schemallic/entry-meta :schemallic/element-meta]))
