package technology.sola.json;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import technology.sola.json.exception.JsonElementTypeException;
import technology.sola.json.exception.JsonNonFiniteNumberException;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JsonElementTest {
  @Test
  void whenAccessingIncorrectType_shouldThrowException() {
    assertThrows(JsonElementTypeException.class, JsonElement.NULL::asArray);
  }

  @Nested
  class numericAccessors {
    @Test
    void asDouble_whenLong_shouldReturnValue() {
      assertEquals(5.0, new JsonElement(5L).asDouble());
    }

    @Test
    void asFloat_whenLong_shouldReturnValue() {
      assertEquals(5.0f, new JsonElement(5).asFloat());
    }

    @Test
    void asDoubleAndAsFloat_whenNotNumber_shouldThrowException() {
      assertThrows(JsonElementTypeException.class, () -> new JsonElement("5").asDouble());
      assertThrows(JsonElementTypeException.class, () -> new JsonElement("5").asFloat());
      assertThrows(JsonElementTypeException.class, JsonElement.NULL::asDouble);
    }

    @Test
    void asInt_whenInRange_shouldReturnValue() {
      assertEquals(Integer.MAX_VALUE, new JsonElement((long) Integer.MAX_VALUE).asInt());
      assertEquals(Integer.MIN_VALUE, new JsonElement((long) Integer.MIN_VALUE).asInt());
    }

    @Test
    void asInt_whenOverflow_shouldThrowException() {
      assertThrows(ArithmeticException.class, () -> new JsonElement(Integer.MAX_VALUE + 1L).asInt());
      assertThrows(ArithmeticException.class, () -> new JsonElement(Integer.MIN_VALUE - 1L).asInt());
    }

    @Test
    void asInt_whenDouble_shouldThrowException() {
      assertThrows(JsonElementTypeException.class, () -> new JsonElement(5.0).asInt());
    }

    @Test
    void containerGetters_shouldUseNewRules() {
      JsonObject jsonObject = new SolaJson().parse("{\"a\":5,\"big\":3000000000,\"arr\":[7,3000000000]}").asObject();

      assertEquals(5.0, jsonObject.getDouble("a"));
      assertEquals(5.0f, jsonObject.getFloat("a"));
      assertThrows(ArithmeticException.class, () -> jsonObject.getInt("big"));
      assertEquals(7.0, jsonObject.getArray("arr").getDouble(0));
      assertThrows(ArithmeticException.class, () -> jsonObject.getArray("arr").getInt(1));
    }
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

  @Nested
  class typePredicates {
    @Test
    void shouldMatchOnlyTheElementType() {
      assertPredicates(new JsonElement(new JsonObject()), true, false, false, false, false, false);
      assertPredicates(new JsonElement(new JsonArray()), false, true, false, false, false, false);
      assertPredicates(new JsonElement("text"), false, false, true, false, false, false);
      assertPredicates(new JsonElement(1L), false, false, false, true, false, false);
      assertPredicates(new JsonElement(1.5), false, false, false, true, false, false);
      assertPredicates(JsonElement.TRUE, false, false, false, false, true, false);
      assertPredicates(JsonElement.NULL, false, false, false, false, false, true);
    }

    @Test
    void whenValueIsNull_shouldOnlyBeNull() {
      assertPredicates(new JsonElement((JsonObject) null), false, false, false, false, false, true);
      assertPredicates(new JsonElement((String) null), false, false, false, false, false, true);
      assertPredicates(new JsonElement((Long) null), false, false, false, false, false, true);
    }

    private void assertPredicates(
      JsonElement element, boolean isObject, boolean isArray, boolean isString, boolean isNumber, boolean isBoolean, boolean isNull
    ) {
      assertEquals(isObject, element.isObject());
      assertEquals(isArray, element.isArray());
      assertEquals(isString, element.isString());
      assertEquals(isNumber, element.isNumber());
      assertEquals(isBoolean, element.isBoolean());
      assertEquals(isNull, element.isNull());
    }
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

  @Nested
  class nonFiniteNumbers {
    @Test
    void doubleConstructor_shouldRejectNaNAndInfinity() {
      for (double value : new double[] { Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY }) {
        JsonNonFiniteNumberException exception = assertThrows(JsonNonFiniteNumberException.class, () -> new JsonElement(value));

        assertEquals(Double.doubleToLongBits(value), Double.doubleToLongBits(exception.getValue()));
      }
    }

    @Test
    void floatConstructor_shouldRejectNaNAndInfinity() {
      for (float value : new float[] { Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY }) {
        assertThrows(JsonNonFiniteNumberException.class, () -> new JsonElement(value));
      }
    }

    @Test
    void containerSetters_shouldRejectNonFiniteValues() {
      assertThrows(JsonNonFiniteNumberException.class, () -> new JsonObject().put("key", Double.NaN));
      assertThrows(JsonNonFiniteNumberException.class, () -> new JsonObject().put("key", Float.valueOf(Float.POSITIVE_INFINITY)));
      assertThrows(JsonNonFiniteNumberException.class, () -> new JsonArray().add(Double.NEGATIVE_INFINITY));
      assertThrows(JsonNonFiniteNumberException.class, () -> new JsonArray().add(Float.valueOf(Float.NaN)));
    }

    @Test
    void finiteExtremes_shouldBeAccepted() {
      assertEquals(Double.MAX_VALUE, new JsonElement(Double.MAX_VALUE).asDouble());
      assertEquals(-Double.MAX_VALUE, new JsonElement(-Double.MAX_VALUE).asDouble());
      assertEquals(Double.MIN_VALUE, new JsonElement(Double.MIN_VALUE).asDouble());
    }
  }
}
