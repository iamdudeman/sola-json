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
```

### Accessing nested values

`at` looks up a nested element using a [JSON Pointer](https://www.rfc-editor.org/rfc/rfc6901). It throws a
`JsonPointerException` if there is no element at the path, while `atOrNull` returns `null`.

```java
JsonObject root = new SolaJson().parse("{\"users\":[{\"name\":\"Ada\"}]}").asObject();

root.at("/users/0/name").asString(); // "Ada"
root.atOrNull("/users/1/name"); // null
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
        public JsonObject toJson(Pojo object) {
            JsonObject jsonObject = new JsonObject();

            jsonObject.put("value", object.value());

            return jsonObject;
        }

        @Override
        public TestPojo toObject(JsonObject jsonObject) {
            return new Pojo(jsonObject.getInt("value"));
        }
    };
}
```

```shell
# Output
1
{"value":1}
```

## Grammar

### Terminals

```
COLON      := :
COMMA      := ,
FALSE      := false
L_BRACKET  := [
L_CURLY    := {
NULL       := null
NUMBER     := ((-[1-9])|0)[0-9]+(.[0-9]+)?([eE][-+]?[0-9]+)
R_BRACKET  := ]
R_CURLY    := }
STRING     := " (Any codepoint except " or \ or control characters) "
TRUE       := true
```

### Rules

```
<root>    := <value>
<object>  := L_CURLY (<pair> (COMMA <pair>)*)? R_BRACKET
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
