package technology.sola.json;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import technology.sola.json.exception.JsonElementTypeException;
import technology.sola.json.exception.JsonMissingKeyException;
import technology.sola.json.exception.SolaJsonException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonObjectTest {
  private static final String TEST_KEY = "testKey";
  private static final String TEST_MISSING_KEY = "testMissingKey";
  private JsonObject root;

  @BeforeEach
  void setup() {
    root = new JsonObject();
  }

  @Nested
  class convenience {
    @Test
    void objectMethods() {
      JsonObject expected = new JsonObject();
      JsonObject defaultValue = new JsonObject();

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getObject(TEST_KEY));
      assertEquals(expected, root.getObject(TEST_KEY, defaultValue));
      assertEquals(expected, root.getObjectOrNull(TEST_KEY));

      root.put(TEST_KEY, (JsonObject) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getObject(TEST_KEY, defaultValue));
      assertNull(root.getObjectOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getObject(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getObjectOrNull(TEST_MISSING_KEY));
    }

    @Test
    void arrayMethods() {
      JsonArray expected = new JsonArray();
      JsonArray defaultValue = new JsonArray();

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getArray(TEST_KEY));
      assertEquals(expected, root.getArray(TEST_KEY, defaultValue));
      assertEquals(expected, root.getArrayOrNull(TEST_KEY));

      root.put(TEST_KEY, (JsonArray) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getArray(TEST_KEY, defaultValue));
      assertNull(root.getArrayOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getArray(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getArrayOrNull(TEST_MISSING_KEY));
    }

    @Test
    void stringMethods() {
      String expected = "";
      String defaultValue = "default";

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getString(TEST_KEY));
      assertEquals(expected, root.getString(TEST_KEY, defaultValue));
      assertEquals(expected, root.getStringOrNull(TEST_KEY));

      root.put(TEST_KEY, (String) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getString(TEST_KEY, defaultValue));
      assertNull(root.getStringOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getString(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getStringOrNull(TEST_MISSING_KEY));
    }

    @Test
    void doubleMethods() {
      double expected = 0.0;
      double defaultValue = 10.0;

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getDouble(TEST_KEY));
      assertEquals(expected, root.getDouble(TEST_KEY, defaultValue));
      assertEquals(expected, root.getDoubleOrNull(TEST_KEY));

      root.put(TEST_KEY, (Double) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getDouble(TEST_KEY, defaultValue));
      assertNull(root.getDoubleOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getDouble(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getDoubleOrNull(TEST_MISSING_KEY));
    }

    @Test
    void floatMethods() {
      float expected = 0.0f;
      float defaultValue = 10.0f;

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getFloat(TEST_KEY));
      assertEquals(expected, root.getFloat(TEST_KEY, defaultValue));
      assertEquals(expected, root.getFloatOrNull(TEST_KEY));

      root.put(TEST_KEY, (Float) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getFloat(TEST_KEY, defaultValue));
      assertNull(root.getFloatOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getFloat(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getFloatOrNull(TEST_MISSING_KEY));
    }

    @Test
    void integerMethods() {
      int expected = 0;
      int defaultValue = 10;

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getInt(TEST_KEY));
      assertEquals(expected, root.getInt(TEST_KEY, defaultValue));
      assertEquals(expected, root.getIntOrNull(TEST_KEY));

      root.put(TEST_KEY, (Integer) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getInt(TEST_KEY, defaultValue));
      assertNull(root.getIntOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getInt(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getIntOrNull(TEST_MISSING_KEY));
    }

    @Test
    void longMethods() {
      long expected = 0L;
      long defaultValue = 10L;

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getLong(TEST_KEY));
      assertEquals(expected, root.getLong(TEST_KEY, defaultValue));
      assertEquals(expected, root.getLongOrNull(TEST_KEY));

      root.put(TEST_KEY, (Long) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getLong(TEST_KEY, defaultValue));
      assertNull(root.getLongOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getLong(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getLongOrNull(TEST_MISSING_KEY));
    }

    @Test
    void booleanMethods() {
      boolean expected = true;
      boolean defaultValue = false;

      root.put(TEST_KEY, expected);
      assertEquals(expected, root.getBoolean(TEST_KEY));
      assertEquals(expected, root.getBoolean(TEST_KEY, defaultValue));
      assertEquals(expected, root.getBooleanOrNull(TEST_KEY));

      root.put(TEST_KEY, (Boolean) null);
      assertTrue(root.isNull(TEST_KEY));
      assertEquals(defaultValue, root.getBoolean(TEST_KEY, defaultValue));
      assertNull(root.getBooleanOrNull(TEST_KEY));

      assertEquals(defaultValue, root.getBoolean(TEST_MISSING_KEY, defaultValue));
      assertNull(root.getBooleanOrNull(TEST_MISSING_KEY));
    }

    @Test
    void nullMethods() {
      root.putNull(TEST_KEY);
      assertTrue(root.isNull(TEST_KEY));
    }

    @Test
    void putMethodsChaining() {
      var result = new JsonObject()
        .put("int", 2)
        .put("long", 3L)
        .put("float", 1.5f)
        .put("double", 2.5)
        .put("boolean", true)
        .put("string", "value")
        .putNull("null")
        .put("array", new JsonArray().add("test"))
        .put("object", new JsonObject().put("string", "value"))
        .put("nullInt", (Integer) null)
        .put("nullLong", (Long) null)
        .put("nullFloat", (Float) null)
        .put("nullDouble", (Double) null)
        .put("nullBoolean", (Boolean) null);

      assertEquals(2, result.getInt("int"));
      assertEquals(3L, result.getLong("long"));
      assertEquals(1.5f, result.getFloat("float"));
      assertEquals(2.5, result.getDouble("double"));
      assertEquals("value", result.getString("string"));
      assertTrue(result.getBoolean("boolean"));
      assertTrue(result.isNull("null"));
      assertEquals("test", result.getArray("array").getString(0));
      assertEquals("value", result.getObject("object").getString("string"));
      assertTrue(result.isNull("nullInt"));
      assertTrue(result.isNull("nullLong"));
      assertTrue(result.isNull("nullFloat"));
      assertTrue(result.isNull("nullDouble"));
      assertTrue(result.isNull("nullBoolean"));
    }
  }

  @Nested
  class putAndSetJsonElement {
    @Test
    void put_shouldReturnThisForChaining() {
      JsonObject result = root
        .put(TEST_KEY, new JsonElement(1))
        .put(TEST_KEY, new JsonElement(2))
        .put("other", (JsonElement) null);

      assertSame(root, result);
      assertEquals(2, root.getInt(TEST_KEY));
      assertSame(JsonElement.NULL, root.get("other"));
      assertEquals("{\"testKey\":2,\"other\":null}", root.toString());
    }

    @Test
    void put_shouldThrowForNullKey() {
      assertThrows(NullPointerException.class, () -> root.put(null, 1));
      assertTrue(root.isEmpty());
    }

    @Test
    @SuppressWarnings("deprecation")
    void set_shouldReturnThisForChaining() {
      JsonObject result = root
        .set(TEST_KEY, new JsonElement("value"))
        .set("other", (JsonElement) null);

      assertSame(root, result);
      assertEquals("value", root.getString(TEST_KEY));
      assertTrue(root.isNull("other"));
    }
  }

  @Nested
  class members {
    @Test
    void shouldAccessAndRemoveMembers() {
      assertTrue(root.isEmpty());

      root.put("a", 1).putNull("b");

      assertEquals(2, root.size());
      assertFalse(root.isEmpty());
      assertTrue(root.containsKey("b"));
      assertFalse(root.containsKey(TEST_MISSING_KEY));
      assertEquals(new JsonElement(1), root.get("a"));
      assertNull(root.get(TEST_MISSING_KEY));

      assertEquals(new JsonElement(1), root.remove("a"));
      assertNull(root.remove("a"));
      assertEquals(1, root.size());

      root.clear();
      assertTrue(root.isEmpty());
    }

    @Test
    void shouldKeepInsertionOrder() {
      root.put("z", 1).put("a", 2).put("m", 3);
      StringBuilder visited = new StringBuilder();

      root.forEach((key, value) -> visited.append(key).append(value.asInt()));

      assertEquals("z1a2m3", visited.toString());
      assertEquals(List.of("z", "a", "m"), List.copyOf(root.keySet()));
    }

    @Test
    void views_shouldReflectChangesAndBeUnmodifiable() {
      Map<String, JsonElement> map = root.asMap();
      root.put(TEST_KEY, 1);

      assertEquals(Map.of(TEST_KEY, new JsonElement(1)), map);
      assertThrows(UnsupportedOperationException.class, () -> map.put("other", null));
      assertThrows(UnsupportedOperationException.class, () -> map.entrySet().iterator().next().setValue(null));
      assertThrows(UnsupportedOperationException.class, () -> root.keySet().remove(TEST_KEY));
    }
  }

  @Nested
  class equality {
    @Test
    void shouldCompareMembersIgnoringOrder() {
      JsonObject one = new JsonObject().put("a", 1).put("b", new JsonObject().put("c", 2));
      JsonObject two = new JsonObject().put("b", new JsonObject().put("c", 2)).put("a", 1);

      assertEquals(one, two);
      assertEquals(one.hashCode(), two.hashCode());
      assertEquals(new JsonElement(one), new JsonElement(two));
      assertNotEquals(one, two.put("a", 2));
      assertNotEquals(one, null);
    }
  }

  @Nested
  class defaultValues {
    @Test
    void getWithDefault_shouldReturnDefaultForMissingKeyAndJsonNull() {
      root.putNull(TEST_KEY);

      assertEquals("default", root.getString(TEST_KEY, "default"));
      assertEquals("default", root.getString(TEST_MISSING_KEY, "default"));
      assertEquals(5, root.getInt(TEST_KEY, 5));
      assertEquals(5, root.getInt(TEST_MISSING_KEY, 5));
    }
  }

  @Nested
  class missingKey {
    @Test
    void requiredGetters_shouldThrowJsonMissingKeyExceptionWithKey() {
      root.put(TEST_KEY, 1);

      Executable[] getters = {
        () -> root.getObject(TEST_MISSING_KEY),
        () -> root.getArray(TEST_MISSING_KEY),
        () -> root.getString(TEST_MISSING_KEY),
        () -> root.getDouble(TEST_MISSING_KEY),
        () -> root.getFloat(TEST_MISSING_KEY),
        () -> root.getInt(TEST_MISSING_KEY),
        () -> root.getLong(TEST_MISSING_KEY),
        () -> root.getBoolean(TEST_MISSING_KEY),
        () -> root.isNull(TEST_MISSING_KEY),
      };

      for (Executable getter : getters) {
        JsonMissingKeyException exception = assertThrows(JsonMissingKeyException.class, getter);

        assertEquals(TEST_MISSING_KEY, exception.getKey());
        assertTrue(exception.getMessage().contains(TEST_MISSING_KEY));
        assertInstanceOf(SolaJsonException.class, exception);
      }
    }

    @Test
    void isNull_shouldReturnFalseForPresentNonNullValue() {
      root.put(TEST_KEY, 1);

      assertFalse(root.isNull(TEST_KEY));
    }
  }

  @Nested
  class deepMerge {
    @Test
    void shouldHaveUniqueKeysFromBothObjects() {
      JsonObject objectOne = new JsonObject();

      objectOne.put("test", 1);
      JsonObject objectTwo = new JsonObject();
      objectTwo.put("test2", 2);

      JsonObject result = objectOne.deepMerge(objectTwo);

      assertEquals(1, result.getInt("test"));
      assertEquals(2, result.getInt("test2"));
    }

    @Test
    void shouldReplaceDuplicateKeysIfNotObjects() {
      JsonObject objectOne = new JsonObject();
      objectOne.put("test", 1);
      JsonObject objectTwo = new JsonObject();
      objectTwo.put("test", 2);

      assertEquals(2, objectOne.deepMerge(objectTwo).getInt("test"));
      assertEquals(1, objectTwo.deepMerge(objectOne).getInt("test"));
    }

    @Test
    void shouldMergeNestedObjects() {
      JsonObject objectOne = new JsonObject();
      JsonObject objectOneNested = new JsonObject();
      objectOne.put("test", objectOneNested);
      objectOneNested.put("test", 1);

      JsonObject objectTwo = new JsonObject();
      JsonObject objectTwoNested = new JsonObject();
      objectTwo.put("test", objectTwoNested);
      objectTwoNested.put("test", 2);

      assertEquals(2, objectOne.deepMerge(objectTwo).getObject("test").getInt("test"));
      assertEquals(1, objectTwo.deepMerge(objectOne).getObject("test").getInt("test"));
    }
  }

  @Nested
  class mapperMethods {
    @Test
    void put_shouldConvertWithMapper() {
      root.put(TEST_KEY, new TestPojo(1, "test"), TestPojo.JSON_MAPPER);

      assertEquals(1, root.getObject(TEST_KEY).getInt("value"));
      assertEquals("test", root.getObject(TEST_KEY).getString("value2"));
    }

    @Test
    void put_shouldStoreJsonNullForNullValue() {
      JsonObject result = root.put(TEST_KEY, null, TestPojo.JSON_MAPPER);

      assertSame(root, result);
      assertTrue(root.isNull(TEST_KEY));
    }

    @Test
    void getObject_shouldConvertWithMapper() {
      root.put(TEST_KEY, new TestPojo(1, "test"), TestPojo.JSON_MAPPER);

      assertEquals(new TestPojo(1, "test"), root.getObject(TEST_KEY, TestPojo.JSON_MAPPER));
      assertEquals(new TestPojo(1, "test"), root.getObjectOrNull(TEST_KEY, TestPojo.JSON_MAPPER));
    }

    @Test
    void getObject_shouldThrowForMissingKey() {
      assertThrows(JsonMissingKeyException.class, () -> root.getObject(TEST_MISSING_KEY, TestPojo.JSON_MAPPER));
    }

    @Test
    void getObjectOrNull_shouldReturnNullForMissingKeyAndJsonNull() {
      root.putNull(TEST_KEY);

      assertNull(root.getObjectOrNull(TEST_KEY, TestPojo.JSON_MAPPER));
      assertNull(root.getObjectOrNull(TEST_MISSING_KEY, TestPojo.JSON_MAPPER));
    }

    @Test
    void getList_shouldConvertWithMapper() {
      List<TestPojo> expected = List.of(new TestPojo(1, "one"), new TestPojo(2, "two"));
      root.put(TEST_KEY, TestPojo.JSON_MAPPER.toJson(expected));

      assertEquals(expected, root.getList(TEST_KEY, TestPojo.JSON_MAPPER));
      assertEquals(expected, root.getListOrNull(TEST_KEY, TestPojo.JSON_MAPPER));
    }

    @Test
    void getList_shouldThrowForMissingKey() {
      assertThrows(JsonMissingKeyException.class, () -> root.getList(TEST_MISSING_KEY, TestPojo.JSON_MAPPER));
    }

    @Test
    void getListOrNull_shouldReturnNullForMissingKeyAndJsonNull() {
      root.putNull(TEST_KEY);

      assertNull(root.getListOrNull(TEST_KEY, TestPojo.JSON_MAPPER));
      assertNull(root.getListOrNull(TEST_MISSING_KEY, TestPojo.JSON_MAPPER));
    }

    @Test
    void getList_shouldConvertWithFunction() {
      root.put(TEST_KEY, new JsonArray().add("a").add("b"));

      assertEquals(List.of("a", "b"), root.getList(TEST_KEY, JsonElement::asString));
      assertEquals(List.of("a", "b"), root.getListOrNull(TEST_KEY, JsonElement::asString));
    }

    @Test
    void getList_withFunction_shouldThrowForMissingKey() {
      assertThrows(JsonMissingKeyException.class, () -> root.getList(TEST_MISSING_KEY, JsonElement::asString));
    }

    @Test
    void getList_withFunction_shouldThrowForWrongElementType() {
      root.put(TEST_KEY, new JsonArray().add("a").add(1));

      assertThrows(JsonElementTypeException.class, () -> root.getList(TEST_KEY, JsonElement::asString));
    }

    @Test
    void getListOrNull_withFunction_shouldReturnNullForMissingKeyAndJsonNull() {
      root.putNull(TEST_KEY);

      assertNull(root.getListOrNull(TEST_KEY, JsonElement::asString));
      assertNull(root.getListOrNull(TEST_MISSING_KEY, JsonElement::asString));
    }
  }
}
