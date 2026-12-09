package technology.sola.json;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import technology.sola.json.exception.JsonElementTypeException;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JsonElementTest {
  @Test
  void whenAccessingIncorrectType_shouldThrowException() {
    assertThrows(JsonElementTypeException.class, JsonElement.NULL::asArray);
  }

  @Test
  void whenPassingNull_shouldBeNull() {
    assertTrue(new JsonElement((Integer) null).isNull());
    assertTrue(new JsonElement((Long) null).isNull());
    assertTrue(new JsonElement((Float) null).isNull());
    assertTrue(new JsonElement((Double) null).isNull());
    assertTrue(new JsonElement((Boolean) null).isNull());
    assertTrue(new JsonElement((String) null).isNull());
    assertTrue(new JsonElement((JsonObject) null).isNull());
    assertTrue(new JsonElement((JsonArray) null).isNull());
  }

  @Test
  void toString_whenTypeString_withEscapedCharacters_shouldProperlyEscape() {
    JsonElement jsonElement = new JsonElement("\"\\");

    String result = jsonElement.toString();

    assertEquals("\"\\\"\\\\\"", result);
  }

  @Nested
  class equalsAndHashCode {
    @Test
    void whenParsedTreesMatch_shouldBeEqual() {
      String json = "{\"a\":[1,2.5,\"three\",true,null,{\"b\":false}],\"c\":{}}";
      JsonElement first = new SolaJson().parse(json);
      JsonElement second = new SolaJson().parse(json);

      assertEquals(first, second);
      assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void whenParsedTreesDiffer_shouldNotBeEqual() {
      SolaJson solaJson = new SolaJson();

      assertNotEquals(solaJson.parse("{\"a\":[1,2]}"), solaJson.parse("{\"a\":[2,1]}"));
      assertNotEquals(solaJson.parse("{\"a\":1}"), solaJson.parse("{\"a\":2}"));
      assertNotEquals(solaJson.parse("{\"a\":1}"), solaJson.parse("{\"b\":1}"));
    }

    @Test
    void whenObjectMemberOrderDiffers_shouldBeEqual() {
      SolaJson solaJson = new SolaJson();
      JsonElement first = solaJson.parse("{\"a\":1,\"b\":2}");
      JsonElement second = solaJson.parse("{\"b\":2,\"a\":1}");

      assertEquals(first, second);
      assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void whenIntegerAndLongHaveSameValue_shouldBeEqual() {
      JsonElement intElement = new JsonElement(5);
      JsonElement longElement = new JsonElement(5L);

      assertEquals(intElement, longElement);
      assertEquals(intElement.hashCode(), longElement.hashCode());
    }

    @Test
    void whenFloatWidensExactlyToDouble_shouldBeEqual() {
      JsonElement floatElement = new JsonElement(2.5f);
      JsonElement doubleElement = new JsonElement(2.5);

      assertEquals(floatElement, doubleElement);
      assertEquals(floatElement.hashCode(), doubleElement.hashCode());
      assertNotEquals(new JsonElement(0.1f), new JsonElement(0.1));
    }

    @Test
    void whenLongAndDoubleHaveSameNumericValue_shouldNotBeEqual() {
      assertNotEquals(new JsonElement(1L), new JsonElement(1.0));
    }

    @Test
    void whenNull_shouldEqualOtherNulls() {
      assertEquals(JsonElement.NULL, new JsonElement((String) null));
      assertEquals(new JsonElement((JsonObject) null), new JsonElement((Long) null));
      assertEquals(JsonElement.NULL.hashCode(), new JsonElement((String) null).hashCode());
      assertNotEquals(JsonElement.NULL, new JsonElement(""));
    }

    @Test
    void whenBooleans_shouldCompareByValue() {
      assertEquals(JsonElement.TRUE, new JsonElement(true));
      assertNotEquals(JsonElement.TRUE, JsonElement.FALSE);
    }

    @Test
    void whenComparedToNonJsonElement_shouldNotBeEqual() {
      assertNotEquals(new JsonElement("a"), "a");
      assertNotEquals(null, new JsonElement("a"));
    }

    @Test
    void whenUsedAsHashSetMember_shouldDeduplicate() {
      Set<JsonElement> set = new HashSet<>();
      set.add(new JsonElement("x"));
      set.add(new JsonElement("x"));
      set.add(new JsonElement(1));
      set.add(new JsonElement(1L));

      assertEquals(2, set.size());
    }
  }
}
