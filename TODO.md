# todo list

## Public API (priority order)

1. Add a common `SolaJsonException` base class (e.g. `JsonParseException` carrying line/column) so callers can catch all JSON errors
2. Throw a descriptive exception (including the key) instead of a bare NPE for missing keys in `getX(key)` / `isNull(key)`
3. Reject or handle `NaN`/`Infinity` doubles, which currently serialize to invalid JSON
4. Add `SolaJson#stringify(JsonElement)` so top-level primitives can round-trip
5. Stop exporting `tokenizer`/`parser` internals from `module-info` (move exceptions to an exported package)
6. Address `JsonObject#put(String, JsonElement)` returning the previous value instead of `this` (add a chaining `set`/`with`, or document it)
7. Rename `JsonObject#merge(JsonObject)` (e.g. `deepMerge`) to avoid confusion with `Map#merge`
8. Fix `getX(key, default)` Javadoc to mention the default is also returned for JSON `null`
9. Use or remove `JsonMapper#getObjectClass()`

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
