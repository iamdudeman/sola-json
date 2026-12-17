# sola-json

SolaJson is a lightweight JSON parsing library for Java 17+ that uses no additional libraries internally.
It started as a project to continue learning about building parsers based on language grammars.

[![Java CI](https://github.com/iamdudeman/sola-json/actions/workflows/ci_build.yml/badge.svg)](https://github.com/iamdudeman/sola-json/actions/workflows/ci_build.yml)
[![Javadocs Link](https://img.shields.io/badge/Javadocs-blue.svg)](https://iamdudeman.github.io/sola-json/)
[![](https://jitpack.io/v/iamdudeman/sola-json.svg)](https://jitpack.io/#iamdudeman/sola-json)

Parser definition based on [json.org](https://www.json.org/json-en.html)

## Download

### Gradle + Jitpack:

```kotlin
repositories {
    maven {
        url = uri("https://jitpack.io")
    }
}

dependencies {
    implementation("com.github.iamdudeman:sola-json:<version>")
}
```

[sola-json jar downloads](https://github.com/iamdudeman/sola-json/releases) hosted on GitHub releases.

## Example usages

### Basic Usage

```java
public class BasicUsage {
    public static void main(String[] args) {
        String jsonString = """
            {
              "key": "value"
            }
            """;
        SolaJson solaJson = new SolaJson();
        JsonObject root = solaJson.parse(jsonString).asObject();
        System.out.println(root.getString("key"));

        root.put("key2", 10);
        System.out.println(solaJson.stringify(root));
        System.out.println(new SolaJson(new JsonSerializerConfig(2)).stringify(root));
        System.out.println(root.toString(2)); // shorthand for pretty printing a single object
    }
}
```

```shell
# Output
value
{"key":"value","key2":10}
{
  "key": "value",
  "key2": 10
}
{
  "key": "value",
  "key2": 10
}
```

The root of a JSON string may be any JSON value, not only an object or array:

```java
SolaJson solaJson = new SolaJson();

solaJson.parse("42").asInt(); // 42
solaJson.stringify(new JsonElement("text")); // "text"
```

### Reading values

`JsonObject` and `JsonArray` have typed accessors for each JSON type. Each accessor comes in three forms:

```java
JsonObject root = new SolaJson().parse("""
    {"name": "Ada", "age": null, "tags": ["math", "engines"]}
    """).asObject();

root.getString("name");                   // "Ada", throws JsonMissingKeyException if the key is missing
root.getInt("score", 0);                  // 0, the default is returned if the key is missing or the value is null
root.getIntOrNull("age");                 // null, returned if the key is missing or the value is null
root.getList("tags", JsonElement::asString); // ["math", "engines"]

root.isNull("age");                       // true
root.get("name").isString();              // true
root.get("name").getType();               // JsonElementType.STRING
```

Each accessor throws a `JsonElementTypeException` if the value is a different type. `getDouble` and `getFloat` accept
any JSON number, while `getInt` and `getLong` require a whole number (`getInt` throws an `ArithmeticException` if the
value does not fit in an `int`).

### Accessing nested values

`at` looks up a nested element using a [JSON Pointer](https://www.rfc-editor.org/rfc/rfc6901). It throws a
`JsonPointerException` if there is no element at the path, while `atOrNull` returns `null`.

```java
JsonObject root = new SolaJson().parse("{\"users\":[{\"name\":\"Ada\"}]}").asObject();

root.at("/users/0/name").asString(); // "Ada"
root.atOrNull("/users/1/name"); // null
```

### Merging objects

`deepMerge` returns a new `JsonObject`, recursively merging nested objects. When both objects have a key, the value
from the argument wins. Neither object is modified.

```java
JsonObject defaults = new SolaJson().parse("{\"server\":{\"port\":80,\"host\":\"localhost\"}}").asObject();
JsonObject overrides = new SolaJson().parse("{\"server\":{\"port\":8080}}").asObject();

defaults.deepMerge(overrides); // {"server":{"port":8080,"host":"localhost"}}
```

### Usage with JsonMapper

```java
public class JsonMapperUsage {
    public static void main(String[] args) {
        String input = """
            {
              "value": 1
            }
            """;
        SolaJson solaJson = new SolaJson();
        Pojo result = solaJson.parse(input, JSON_MAPPER);
        System.out.println(result.value());

        Pojo pojo = new Pojo(10);
        System.out.println(solaJson.stringify(pojo, JSON_MAPPER));
    }

    public record Pojo(int value) {
    }

    static JsonMapper<Pojo> JSON_MAPPER = new JsonMapper<>() {
        @Override
        public Class<Pojo> getObjectClass() {
            return Pojo.class;
        }

        @Override
        public JsonObject toJson(Pojo object) {
            JsonObject jsonObject = new JsonObject();

            jsonObject.put("value", object.value());

            return jsonObject;
        }

        @Override
        public Pojo toObject(JsonObject jsonObject) {
            return new Pojo(jsonObject.getInt("value"));
        }
    };
}
```

```shell
# Output
1
{"value":10}
```

Mappers can also be used directly on `JsonObject` and `JsonArray` members, for example
`root.getObject("pojo", JSON_MAPPER)`, `root.getList("pojos", JSON_MAPPER)` and `root.put("pojo", pojo, JSON_MAPPER)`.

### Error handling

Every exception thrown by sola-json extends `SolaJsonException`, which is a `RuntimeException`. Errors in the JSON
string itself throw a `JsonParseException` that reports where the error is:

```java
try {
    new SolaJson().parse("{\"key\": tru}");
} catch (JsonParseException e) {
    System.out.println(e.getMessage());
    System.out.println(e.getLine() + ":" + e.getColumn());
}
```

| Exception                      | Thrown when                                                             |
|--------------------------------|-------------------------------------------------------------------------|
| `JsonParseException`           | the JSON string is invalid (subclasses describe the specific error)     |
| `JsonElementTypeException`     | a value is read as the wrong type, for example `asString()` on a number |
| `JsonMissingKeyException`      | a required key is not present in a `JsonObject`                         |
| `JsonPointerException`         | a JSON Pointer is invalid or `at` finds no element                      |
| `JsonNonFiniteNumberException` | a `NaN` or infinite number is used as a JSON value                      |

## Migrating from 4.x

5.0.0 includes breaking changes:

* `JsonObject` no longer extends `LinkedHashMap` and `JsonArray` no longer extends `ArrayList`. Common methods such as
  `get`, `put`, `remove`, `size`, `keySet`, `forEach` and iteration over a `JsonArray` are still available. Use
  `JsonObject#asMap()` or `JsonArray#asList()` when a `Map` or `List` is needed.
* All exceptions moved to the `technology.sola.json.exception` package. The `technology.sola.json.parser.exception`
  and `technology.sola.json.tokenizer.exception` packages were removed.
* The `technology.sola.json.parser` and `technology.sola.json.tokenizer` packages are no longer exported by the
  module. Use `SolaJson` instead.
* All exceptions now extend `SolaJsonException`.
* Reading a missing key with an accessor such as `getString(key)` throws `JsonMissingKeyException` instead of a
  `NullPointerException`.
* `NaN` and infinite numbers are rejected with `JsonNonFiniteNumberException` instead of producing invalid JSON.
* Parsing an empty or whitespace-only string throws an `InvalidSyntaxException` (a `JsonParseException`) instead of
  an `ArrayIndexOutOfBoundsException`.
* The root of a JSON string may now be any JSON value, not only an object or array.

## Grammar

### Terminals

```
COLON      := :
COMMA      := ,
FALSE      := false
L_BRACKET  := [
L_CURLY    := {
NULL       := null
NUMBER     := -?(0|[1-9][0-9]*)(\.[0-9]+)?([eE][-+]?[0-9]+)?
R_BRACKET  := ]
R_CURLY    := }
STRING     := " (Any codepoint except " or \ or control characters) "
TRUE       := true
```

### Rules

```
<root>    := <value>
<object>  := L_CURLY (<pair> (COMMA <pair>)*)? R_CURLY
<array>   := L_BRACKET (<value> (COMMA <value>)*)? R_BRACKET
<pair>    := STRING COLON <value>
<value>   := STRING | NUMBER | <object> | <array> | TRUE | FALSE | NULL
```

## Testing

### Validity

Used test files from [JSON.org](https://www.json.org/JSON_checker/) to verify parser functionality.

### Performance

Used data from [JSON placeholder](https://jsonplaceholder.typicode.com/) (small files) and San Francisco data (big file)
for performance testing.

Benchmarked against [Google gson](https://github.com/google/gson) and [Jackson](https://github.com/FasterXML/jackson).

[jmh](https://github.com/openjdk/jmh) benchmark file can be
viewed [here](src/test/java/technology/sola/json/jmh/SolaJsonBenchmark.java)

Execute benchmark via Gradle task `jmhBenchmark` in verification category. Each benchmark runs once per input file.
A subset can be run by passing JMH arguments, for example:

```shell
./gradlew jmhBenchmark --args="solaJson -p file=big-file"
```

Results (average time per parse, lower is better; JDK 17, `Mode.AverageTime`, 2 forks × 5 iterations):

| File                 | Size    | sola-json | sola-json (tokenize only) | gson      | Jackson   |
|----------------------|---------|-----------|---------------------------|-----------|-----------|
| users.json           | 5.6 KB  | 11.3 µs   | 8.7 µs                    | 8.9 µs    | 7.8 µs    |
| comments.json        | 158 KB  | 393 µs    | 313 µs                    | 329 µs    | 207 µs    |
| photos.json          | 1.1 MB  | 2.15 ms   | 1.45 ms                   | 1.51 ms   | 1.35 ms   |
| big-file.json        | 8.7 MB  | 21.8 ms   | 15.4 ms                   | 16.6 ms   | 12.6 ms   |
