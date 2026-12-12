package technology.sola.json.parser;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import technology.sola.json.JsonArray;
import technology.sola.json.JsonElement;
import technology.sola.json.JsonObject;
import technology.sola.json.exception.InvalidSyntaxException;
import technology.sola.json.exception.NumberOutOfRangeException;
import technology.sola.json.tokenizer.TokenType;
import technology.sola.json.tokenizer.JsonTokenizer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonParserTest {
  @Test
  void whenInvalidRoot_shouldThrowException() {
    String input = " : ";

    InvalidSyntaxException invalidSyntaxException = assertThrows(InvalidSyntaxException.class, () -> parse(input));
    assertEquals(2, invalidSyntaxException.getColumn());
    assertEquals(TokenType.COLON.name(), invalidSyntaxException.getActual());
    var expectedList = invalidSyntaxException.getExpected();
    assertTrue(expectedList.contains(TokenType.L_BRACKET.name()));
    assertTrue(expectedList.contains(TokenType.L_CURLY.name()));
    assertTrue(expectedList.contains(TokenType.STRING.name()));
  }

  @Test
  void whenEmptyOrWhitespaceOnly_shouldThrowSyntaxException() {
    InvalidSyntaxException emptyException = assertThrows(InvalidSyntaxException.class, () -> parse(""));
    assertEquals(TokenType.EOF.name(), emptyException.getActual());
    assertEquals(1, emptyException.getLine());
    assertEquals(1, emptyException.getColumn());

    InvalidSyntaxException whitespaceException = assertThrows(InvalidSyntaxException.class, () -> parse("  \n "));
    assertEquals(TokenType.EOF.name(), whitespaceException.getActual());
  }

  @Test
  void whenPrimitiveRoot_shouldParse() {
    assertEquals(new JsonElement("test"), parse(" \"test\" "));
    assertEquals(new JsonElement(12L), parse("12"));
    assertEquals(new JsonElement(-1.5), parse("-1.5"));
    assertEquals(JsonElement.TRUE, parse("true"));
    assertEquals(JsonElement.FALSE, parse("false"));
    assertEquals(JsonElement.NULL, parse("null"));
  }

  @Test
  void whenPrimitiveRootFollowedByMore_shouldThrowException() {
    InvalidSyntaxException invalidSyntaxException = assertThrows(InvalidSyntaxException.class, () -> parse("1 2"));

    assertEquals(TokenType.NUMBER.name(), invalidSyntaxException.getActual());
    assertEquals(List.of(TokenType.EOF.name()), invalidSyntaxException.getExpected());
  }

  @Test
  void whenInvalidValue_shouldThrowException() {
    String input = """
      {
        "key": }
      }
      """;

    InvalidSyntaxException invalidSyntaxException = assertThrows(InvalidSyntaxException.class, () -> parse(input));
    assertEquals(2, invalidSyntaxException.getLine());
    assertEquals(10, invalidSyntaxException.getColumn());
    assertEquals(TokenType.R_CURLY.name(), invalidSyntaxException.getActual());
    var expectedList = invalidSyntaxException.getExpected();
    assertTrue(expectedList.contains(TokenType.L_BRACKET.name()));
    assertTrue(expectedList.contains(TokenType.L_CURLY.name()));
    assertTrue(expectedList.contains(TokenType.TRUE.name()));
    assertTrue(expectedList.contains(TokenType.FALSE.name()));
    assertTrue(expectedList.contains(TokenType.NULL.name()));
    assertTrue(expectedList.contains(TokenType.STRING.name()));
    assertTrue(expectedList.contains(TokenType.NUMBER.name()));
  }

  @Nested
  class parse {
    @Nested
    class rootObject {
      @Test
      void shouldHandleSinglePair() {
        String input = """
          {
            "test": "value"
          }
          """;

        JsonObject result = parse(input).asObject();

        assertEquals("value", result.getString("test"));
      }

      @Test
      void shouldHandleNestedObjects() {
        String input = """
          {
            "test": {
              "test2": "value"
            }
          }
          """;

        JsonObject result = parse(input).asObject();

        assertEquals("value", result.getObject("test").getString("test2"));
      }

      @Test
      void shouldHandlePairsOfAllValueTypes() {
        String input = """
          {
            "string": "test",
            "object": {},
            "array": [],
            "true": true,
            "false": false,
            "null": null,
            "number": -2.3e2
          }
          """;

        JsonObject result = parse(input).asObject();

        assertEquals("test", result.getString("string"));
        assertEquals(new JsonObject(), result.getObject("object"));
        assertEquals(new JsonArray(), result.getArray("array"));
        assertTrue(result.getBoolean("true"));
        assertFalse(result.getBoolean("false"));
        assertTrue(result.isNull("null"));
        assertEquals(-2.3e2f, result.getFloat("number"));
      }
    }

    @Nested
    class rootArray {
      @Test
      void shouldHandleEmptyArray() {
        String input = """
          []
          """;

        JsonArray result = parse(input).asArray();

        assertEquals(0, result.size());
      }

      @Test
      void shouldHandleBasicArray() {
        String input = """
            [true, null, false]
            """;

        JsonArray result = parse(input).asArray();

        assertTrue(result.getBoolean(0));
        assertTrue(result.isNull(1));
        assertFalse(result.getBoolean(2));
      }

      @Test
      void shouldHandleNestedArray() {
        String input = """
            [true, [false]]
            """;

        JsonArray result = parse(input).asArray();

        assertTrue(result.getBoolean(0));
        assertFalse(result.getArray(1).getBoolean(0));
      }

      @Test
      void shouldHandleArrayWithAllTypes() {
        String input = """
            ["testString", {}, [], true, false, null, -2.3e2]
            """;

        JsonArray result = parse(input).asArray();

        assertEquals("testString", result.getString(0));
        assertEquals(new JsonObject(), result.getObject(1));
        assertEquals(new JsonArray(), result.getArray(2));
        assertTrue(result.getBoolean(3));
        assertFalse(result.getBoolean(4));
        assertTrue(result.isNull(5));
        assertEquals(-2.3e2f, result.getFloat(6));
      }
    }
  }

  @Nested
  class numberOutOfRange {
    @Test
    void whenDoubleOverflows_shouldThrowWithLineAndColumn() {
      NumberOutOfRangeException exception = assertThrows(NumberOutOfRangeException.class, () -> parse("{\n  \"a\": -1e400\n}"));

      assertEquals("-1e400", exception.getValue());
      assertEquals(2, exception.getLine());
      assertEquals(8, exception.getColumn());
    }

    @Test
    void whenDoubleUnderflows_shouldParseAsZero() {
      assertEquals(0.0, parse("[1e-400]").asArray().getDouble(0));
    }

    @Test
    void whenDoubleIsLarge_shouldParse() {
      assertEquals(1e308, parse("[1e308]").asArray().getDouble(0));
    }
  }

  private JsonElement parse(String input) {
    JsonTokenizer jsonTokenizer = new JsonTokenizer(input);
    JsonParser jsonParser = new JsonParser(jsonTokenizer);

    return jsonParser.parse();
  }
}
