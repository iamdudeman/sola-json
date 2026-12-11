# todo list

## Convenience methods (priority order)

1. Primitive list helpers: `getStringList(key)` (and Int/Long/Double variants), `JsonArray#asStringList()`
2. Type predicates on `JsonElement`: `isObject()`, `isArray()`, `isString()`, `isNumber()`, `isBoolean()`
3. Static factories: `JsonElement.of(...)`, `JsonArray.of(...)`, `JsonObject.of(...)` or a builder
4. I/O overloads: `parse(Reader | InputStream | Path)`, `stringify(JsonElement, Appendable)`
5. `deepCopy()` on `JsonObject` and `JsonArray`
6. Pretty-print shortcut: `SolaJson.pretty()` or `stringify(element, spaces)`
7. `Optional`-returning getters (e.g. `findString(key)`)
8. JSON Pointer path accessor: `obj.at("/a/b/0")`

## Performance

1. JsonTokenizer#tokenString method improvements
