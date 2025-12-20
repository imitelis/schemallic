# schemallic
#### /SKEE-muh-lik/

A Clojure library that converts [Schema](https://github.com/plumatic/schema) definitions to [Malli](https://github.com/metosin/malli) schemas, enabling seamless migration between these validation libraries.

## Features

- **Complete Schema→Malli conversion** - Supports all major Schema constructs
- **Primitive type mapping** - `s/Str`, `s/Int`, `s/Num`, `s/Bool`, `s/Uuid`, `s/Keyword`, `s/Symbol`, `s/Inst`, `s/Any`
- **Composite schemas** - Maps, vectors, sets, tuples with proper Malli equivalents
- **Advanced constructs** - `s/enum`, `s/eq`, `s/maybe`, `s/conditional` with intelligent branch handling
- **Function predicates** - Converts predicate functions to `[:fn predicate]` schemas
- **Regex patterns** - Preserves regex validation with `[:re pattern]`
- **Nested structures** - Deep conversion of complex nested schemas
- **Custom equality** - Handles function comparisons and nested schema validation

## What Works

### Schema Constructs
- **`s/conditional`** - Converts to `[:or branch1 branch2 ...]` by extracting schemas from predicate-schema pairs
- **All primitive types** - Direct mapping to Malli equivalents
- **Function predicates** - `pos?`, `string?`, custom functions become `[:fn predicate]`
- **Collections** - Sets, vectors, maps with element type preservation
- **Regex patterns** - `#"pattern"` becomes `[:re #"pattern"]`
- **Nested structures** - Deep conversion of complex nested schemas
- **Custom equality** - Handles function comparisons and nested schema validation
- **Type adaptation** - Handles Malli type differences (e.g., `s/Num` → `number?`, `s/Uuid` → `uuid?`, `s/Inst` → `inst?`)

### What We Ignore
- **`s/defschema`** - Schema definition, not validation logic
- **`s/pre-cond`** - Polymorphic dispatch not needed for basic validation
- **`s/protocol`** - Protocol validation beyond scope

## General map

```
┌───────────────┐
│    Core       │ <- Types, predicates, core functions
└───────┬───────┘
        │
┌───────▼───────┐
│   Generators  │ <- Primitives, keys, values, orchestration
└───────┬───────┘
        │
┌───────▼───────┐
│   Converter   │ <- schema->malli translation
└───────┬───────┘
        │
┌───────▼───────┐
│   Interop     │ <- runtime & schema/Malli bridging
└───────┬───────┘
        │
┌───────▼───────┐
│   Helpers     │ <- registry, runtime/compile validation
└───────┬───────┘
        │
┌───────▼──────────┐
│   Tests/Fixtures │ <- functional, performance, valid/invalid
└──────────────────┘
```

## Usage

```clojure
(require '[schemallic.core :refer [schema->malli]])

;; Basic conversion
(schema->malli s/Str)
;; => :string

;; Complex schemas
(schema->malli {:name s/Str 
                :age (s/conditional pos? s/Int)
                :tags #{s/Keyword}})
;; => [:map 
;;     [:name :string]
;;     [:age [:fn pos?]]  
;;     [:tags [:set :keyword]]]

;; Function predicates
(schema->malli (s/conditional string? s/Str number? s/Int))
;; => [:or :string :int]
```

## Testing

```
lein test
```

The library includes comprehensive test suites covering primitive types, nested structures, function predicates, and complex real-world schemas.

## Guidelines

- **Functions in schemas** - Only predicate functions (those returning boolean) are supported
- **Schema functions** - Functions that return schemas (like `s/maybe`, `s/enum`) are converted to their Malli equivalents
- **Conditional logic** - `s/conditional` extracts the schema parts, ignoring predicates in final Malli output
- **Type preservation** - All type information is maintained during conversion

## Contributing

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Ensure all tests pass
5. Submit a pull request

Focus areas for contribution:
- Additional Schema construct support
- Performance optimizations
- Error handling improvements
- Documentation and examples

## License

Copyright © David Saavedra (imitelis)

Distributed under the [Eclipse Public License 1.0](LICENSE).