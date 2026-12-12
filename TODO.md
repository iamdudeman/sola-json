# todo list

## Convenience methods (priority order)

1. Type predicates on `JsonElement`: `isObject()`, `isArray()`, `isString()`, `isNumber()`, `isBoolean()`
2. I/O overloads: `parse(Reader | InputStream | Path)`, `stringify(JsonElement, Appendable)`
3. `deepCopy()` on `JsonObject` and `JsonArray`
4. `Optional`-returning getters (e.g. `findString(key)`)
5. JSON Pointer path accessor: `obj.at("/a/b/0")`

## Performance

1. JsonTokenizer#tokenString method improvements
