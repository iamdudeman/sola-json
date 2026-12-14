# todo list

## Bugs

1. Inherited collection methods bypass the null guards: `JsonObject#putAll`/`putIfAbsent`/`replace`/`merge`/`compute` and `JsonArray#set`/`addAll`/`replaceAll` can store a Java `null` (and `JsonObject` accepts a `null` key), which makes serialization throw `NullPointerException`
    * consider using internal LinkedHashMap and ArrayList to not expose internal methods

## Convenience methods (priority order)

1. `deepCopy()` on `JsonObject` and `JsonArray`
2. JSON Pointer path accessor: `obj.at("/a/b/0")`

## Performance

1. JsonTokenizer#tokenString method improvements
