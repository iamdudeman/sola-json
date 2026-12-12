# todo list

## Convenience methods (priority order)

1. I/O overloads: `parse(Reader | InputStream | Path)`, `stringify(JsonElement, Appendable)`
2. `deepCopy()` on `JsonObject` and `JsonArray`
3. `Optional`-returning getters (e.g. `findString(key)`)
4. JSON Pointer path accessor: `obj.at("/a/b/0")`

## Performance

1. JsonTokenizer#tokenString method improvements
