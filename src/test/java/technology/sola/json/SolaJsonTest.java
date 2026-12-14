package technology.sola.json;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import technology.sola.json.exception.JsonParseException;
import technology.sola.json.serializer.JsonSerializerConfig;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SolaJsonTest {
  private SolaJson solaJson;
  private SolaJson solaJsonWithSpaces;

  @BeforeEach
  void setup() {
    solaJson = new SolaJson();
    solaJsonWithSpaces = new SolaJson(new JsonSerializerConfig(2));
  }

  @Nested
  class stringifyJsonElement {
    @Test
    void primitives_shouldRoundTrip() {
      List<JsonElement> elements = List.of(
        new JsonElement("te\"st\n"),
        new JsonElement(42L),
        new JsonElement(-1.25),
        JsonElement.TRUE,
        JsonElement.FALSE,
        JsonElement.NULL
      );

      for (JsonElement element : elements) {
        String json = solaJson.stringify(element);

        assertEquals(element, solaJson.parse(json), json);
      }
    }

    @Test
    void primitives_shouldSerializeAsJsonLiterals() {
      assertEquals("\"test\"", solaJson.stringify(new JsonElement("test")));
      assertEquals("42", solaJson.stringify(new JsonElement(42)));
      assertEquals("true", solaJson.stringify(JsonElement.TRUE));
      assertEquals("null", solaJson.stringify(JsonElement.NULL));
    }

    @Test
    void containers_shouldMatchContainerOverloads() {
      JsonObject jsonObject = new JsonObject().put("a", new JsonArray().add(1).add("b"));

      assertEquals(solaJsonWithSpaces.stringify(jsonObject), solaJsonWithSpaces.stringify(new JsonElement(jsonObject)));
      assertEquals(jsonObject, solaJson.parse(solaJson.stringify(new JsonElement(jsonObject))).asObject());
    }
  }

  /**
   * This test suite verifies parser functionality using test files from [JSON.org](https://www.json.org/JSON_checker/).
   */
  @Nested
  class JsonStandardValidity {
    @Test
    void expectedPasses() throws IOException {
      List<String> failedTestFiles = new ArrayList<>();

      for (var file : getResourceFiles("/validity/pass")) {
        var fileContents = Files.readString(file.toPath());

        try {
          solaJson.parse(fileContents);
        } catch (Exception e) {
          failedTestFiles.add(file.getName());
        }
      }

      if (!failedTestFiles.isEmpty()) {
        fail("File(s) that are valid failed to parse [" + String.join(", ", failedTestFiles) + "]");
      }
    }

    @Test
    void expectedFailures() throws IOException {
      List<String> failedTestFiles = new ArrayList<>();

      for (var file : getResourceFiles("/validity/fail")) {
        var fileContents = Files.readString(file.toPath());

        try {
          solaJson.parse(fileContents);
          failedTestFiles.add(file.getName());
        } catch (Exception ex) {
          if (!(ex instanceof JsonParseException)) {
            fail("Expected a JsonParseException for test file [" + file.getName() + "]", ex);
          }
        }
      }

      if (!failedTestFiles.isEmpty()) {
        fail("File(s) parsed successfully but should be considered invalid [" + String.join(", ", failedTestFiles) + "]");
      }
    }

    private File[] getResourceFiles(String path) {
      var url = getClass().getResource(path);

      assert url != null;

      return new File(url.getFile()).listFiles();
    }
  }

  @Test
  void deserialize() {
    String jsonString = """
      {
        "test": "test2",
        "testObject": {
          "test": "value"
        },
        "null": null,
        "true": true,
        "false": false,
        "number": 10E2,
        "testArray": [
          {
            "test": "value"
          }
        ]
      }
      """;

    JsonObject root = solaJson.parse(jsonString).asObject();

    assertEquals("test2", root.getString("test"));
    assertTrue(root.isNull("null"));
    assertTrue(root.getBoolean("true"));
    assertFalse(root.getBoolean("false"));
    assertEquals(1000, root.getDouble("number"));
    assertEquals("value", root.getObject("testObject").getString("test"));
    assertEquals("value", root.getArray("testArray").getObject(0).getString("test"));
  }

  @Test
  void serialize() {
    JsonArray jsonArray = new JsonArray();
    jsonArray.addNull();
    jsonArray.add(true);
    jsonArray.add(new JsonObject());

    JsonObject jsonObject = new JsonObject();
    jsonObject.put("key2", false);
    jsonObject.put("array", jsonArray);
    jsonObject.put("key", "value");

    String serialized = solaJson.stringify(jsonObject);

    assertEquals(
      "{\"key2\":false,\"array\":[null,true,{}],\"key\":\"value\"}",
      serialized
    );
  }

  @Test
  void serialize_shouldEscapeObjectKeys() {
    JsonObject jsonObject = new JsonObject();
    jsonObject.put("quo\"te", 1);
    jsonObject.put("back\\slash", 2);
    jsonObject.put("new\nline", 3);

    String serialized = solaJson.stringify(jsonObject);

    assertEquals(
      "{\"quo\\\"te\":1,\"back\\\\slash\":2,\"new\\nline\":3}",
      serialized
    );
    assertEquals(jsonObject, solaJson.parse(serialized).asObject());
  }

  @Test
  void serialize_shouldEscapeControlCharacters() {
    JsonObject jsonObject = new JsonObject();
    jsonObject.put("key\u0001", "value\u0000\u001f\u2028");

    String serialized = solaJson.stringify(jsonObject);

    assertEquals(
      "{\"key\\u0001\":\"value\\u0000\\u001f\\u2028\"}",
      serialized
    );
    assertEquals(jsonObject, solaJson.parse(serialized).asObject());
  }

  @Test
  void serialize_shouldEscapeLoneSurrogates() {
    JsonArray jsonArray = new JsonArray();
    jsonArray.add("\uD800");
    jsonArray.add("a\uDC00b");
    jsonArray.add("\uDC00\uD800");
    jsonArray.add("\uD83D\uDE00");

    String serialized = solaJson.stringify(jsonArray);

    assertEquals(
      "[\"\\ud800\",\"a\\udc00b\",\"\\udc00\\ud800\",\"\uD83D\uDE00\"]",
      serialized
    );
  }

  @Test
  void serialize_withSpaces() {
    JsonArray jsonArray = new JsonArray();
    jsonArray.addNull();
    jsonArray.add(true);
    JsonObject nestedObject = new JsonObject();
    nestedObject.put("key", "value");
    jsonArray.add(nestedObject);

    JsonObject jsonObject = new JsonObject();
    jsonObject.put("key2", false);
    jsonObject.put("array", jsonArray);
    jsonObject.put("key3", new JsonObject());
    jsonObject.put("key4", new JsonArray());
    jsonObject.put("key", "value");

    String serialized = solaJsonWithSpaces.stringify(jsonObject);

    assertEquals(
        """
        {
          "key2": false,
          "array": [
            null,
            true,
            {
              "key": "value"
            }
          ],
          "key3": {},
          "key4": [],
          "key": "value"
        }""",
      serialized
    );
  }

  @Nested
  class withMapper {
    @Test
    void parse() {
      String input = """
        {
          "value": 1,
          "value2": "test"
        }
        """;

      TestPojo result = solaJson.parse(input, TestPojo.JSON_MAPPER);

      assertEquals(1, result.value());
      assertEquals("test", result.value2());
    }

    @Test
    void parseList() {
      String input = """
        [
          {
            "value": 1,
            "value2": "test"
          }
        ]
        """;

      List<TestPojo> result = solaJson.parseList(input, TestPojo.JSON_MAPPER);

      assertEquals(1, result.get(0).value());
      assertEquals("test", result.get(0).value2());
    }

    @Test
    void stringify() {
      TestPojo testPojo = new TestPojo(1, "test");

      String result = solaJson.stringify(testPojo, TestPojo.JSON_MAPPER);

      assertEquals("{\"value2\":\"test\",\"value\":1}", result);
    }

    @Test
    void stringify_withSpaces() {
      TestPojo testPojo = new TestPojo(1, "test");

      String result = solaJsonWithSpaces.stringify(testPojo, TestPojo.JSON_MAPPER);

      assertEquals("""
        {
          "value2": "test",
          "value": 1
        }""", result);
    }

    @Test
    void stringifyList() {
      List<TestPojo> list = List.of(new TestPojo(1, "test"));

      String result = solaJson.stringify(list, TestPojo.JSON_MAPPER);

      assertEquals("[{\"value2\":\"test\",\"value\":1}]", result);
    }

    @Test
    void stringifyList_withSpaces() {
      List<TestPojo> list = List.of(new TestPojo(1, "test"));

      String result = solaJsonWithSpaces.stringify(list, TestPojo.JSON_MAPPER);

      assertEquals("""
        [
          {
            "value2": "test",
            "value": 1
          }
        ]""", result);
    }
  }
}
