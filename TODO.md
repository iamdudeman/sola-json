# todo list

## Performance

* JsonTokenizer#tokenString method improvements

## Public API (priority order)

1. Implement `equals`/`hashCode` on `JsonElement` (currently identity-based, so parsed trees never compare equal)
2. Allow `asDouble()`/`asFloat()` to accept `LONG` values; make `asInt()` fail on overflow (`Math.toIntExact`) instead of silently truncating
3. Add a common `SolaJsonException` base class (e.g. `JsonParseException` carrying line/column) so callers can catch all JSON errors
4. Throw a descriptive exception (including the key) instead of a bare NPE for missing keys in `getX(key)` / `isNull(key)`
5. Reject or handle `NaN`/`Infinity` doubles, which currently serialize to invalid JSON
6. Add `SolaJson#stringify(JsonElement)` so top-level primitives can round-trip
7. Stop exporting `tokenizer`/`parser` internals from `module-info` (move exceptions to an exported package)
8. Address `JsonObject#put(String, JsonElement)` returning the previous value instead of `this` (add a chaining `set`/`with`, or document it)
9. Rename `JsonObject#merge(JsonObject)` (e.g. `deepMerge`) to avoid confusion with `Map#merge`
10. Fix `getX(key, default)` Javadoc to mention the default is also returned for JSON `null`
11. Use or remove `JsonMapper#getObjectClass()`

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
