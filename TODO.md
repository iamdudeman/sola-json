# todo list

## Public API (priority order)

1. Use or remove `JsonMapper#getObjectClass()`

## Convenience methods (priority order)

1. Mapper integration on containers: `getObject(key, mapper)`, `getList(key, mapper)`, `put(key, value, mapper)`
2. Primitive list helpers: `getStringList(key)` (and Int/Long/Double variants), `JsonArray#asStringList()`
3. Type predicates on `JsonElement`: `isObject()`, `isArray()`, `isString()`, `isNumber()`, `isBoolean()`
4. Static factories: `JsonElement.of(...)`, `JsonArray.of(...)`, `JsonObject.of(...)` or a builder
5. I/O overloads: `parse(Reader | InputStream | Path)`, `stringify(JsonElement, Appendable)`
6. `deepCopy()` on `JsonObject` and `JsonArray`
7. Pretty-print shortcut: `SolaJson.pretty()` or `stringify(element, spaces)`
8. `Optional`-returning getters (e.g. `findString(key)`)
9. JSON Pointer path accessor: `obj.at("/a/b/0")`

## Performance

1. JsonTokenizer#tokenString method improvements
