# todo list

## Bugs

1. Empty input (`parse("")`, an empty file) throws `ArrayIndexOutOfBoundsException` from the `JsonTokenizer` constructor instead of a `SolaJsonException`
2. Object keys are not escaped when serializing: a key containing `"` or `\` produces invalid JSON

## Convenience methods (priority order)

1. `deepCopy()` on `JsonObject` and `JsonArray`
2. `Optional`-returning getters (e.g. `findString(key)`)
3. JSON Pointer path accessor: `obj.at("/a/b/0")`

## Performance

1. JsonTokenizer#tokenString method improvements
