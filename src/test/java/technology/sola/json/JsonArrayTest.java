package technology.sola.json;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import technology.sola.json.exception.JsonElementTypeException;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonArrayTest {
  private JsonArray root;

  @BeforeEach
  void setup() {
    root = new JsonArray();
  }

  @Nested
  class convenience {
    @Test
    void objectMethods() {
      JsonObject expected = new JsonObject();

      root.add(expected);
      assertEquals(expected, root.getObject(0));
      assertEquals(expected, root.getObjectOrNull(0));

      root.add((JsonObject) null);
      assertTrue(root.isNull(1));
      assertNull(root.getObjectOrNull(1));
    }

    @Test
    void arrayMethods() {
      JsonArray expected = new JsonArray();

      root.add(expected);
      assertEquals(expected, root.getArray(0));
      assertEquals(expected, root.getArrayOrNull(0));

      root.add((JsonArray) null);
      assertTrue(root.isNull(1));
      assertNull(root.getArrayOrNull(1));
    }

    @Test
    void stringMethods() {
      String expected = "";

      root.add(expected);
      assertEquals(expected, root.getString(0));
      assertEquals(expected, root.getStringOrNull(0));

      root.add((String) null);
      assertTrue(root.isNull(1));
      assertNull(root.getStringOrNull(1));
    }

    @Test
    void doubleMethods() {
      double expected = 0.0;

      root.add(expected);
      assertEquals(expected, root.getDouble(0));
      assertEquals(expected, root.getDoubleOrNull(0));

      root.add((Double) null);
      assertTrue(root.isNull(1));
      assertNull(root.getDoubleOrNull(1));
    }

    @Test
    void floatMethods() {
      float expected = 0.0f;

      root.add(expected);
      assertEquals(expected, root.getFloat(0));
      assertEquals(expected, root.getFloatOrNull(0));

      root.add((Float) null);
      assertTrue(root.isNull(1));
      assertNull(root.getFloatOrNull(1));
    }

    @Test
    void longMethods() {
      long expected = 0L;

      root.add(expected);
      assertEquals(expected, root.getLong(0));
      assertEquals(expected, root.getLongOrNull(0));

      root.add((Long) null);
      assertTrue(root.isNull(1));
      assertNull(root.getLongOrNull(1));
    }

    @Test
    void intMethods() {
      int expected = 0;

      root.add(expected);
      assertEquals(expected, root.getInt(0));
      assertEquals(expected, root.getIntOrNull(0));

      root.add((Integer) null);
      assertTrue(root.isNull(1));
      assertNull(root.getIntOrNull(1));
    }

    @Test
    void booleanMethods() {
      boolean expected = true;

      root.add(expected);
      assertEquals(expected, root.getBoolean(0));
      assertEquals(expected, root.getBooleanOrNull(0));

      root.add((Boolean) null);
      assertTrue(root.isNull(1));
      assertNull(root.getBooleanOrNull(1));
    }

    @Test
    void nullMethods() {
      root.addNull();
      assertTrue(root.isNull(0));
    }

    @Test
    void addMethodsChaining() {
      JsonArray result = new JsonArray()
        .add(2)
        .add(3L)
        .add(1.5f)
        .add(2.5)
        .add(true)
        .add("value")
        .addNull()
        .add(new JsonArray().add("test"))
        .add(new JsonObject().put("string", "value"))
        .add((Integer) null)
        .add((Long) null)
        .add((Float) null)
        .add((Double) null)
        .add((Boolean) null)
        ;

      assertEquals(2, result.getInt(0));
      assertEquals(3L, result.getLong(1));
      assertEquals(1.5f, result.getFloat(2));
      assertEquals(2.5, result.getDouble(3));
      assertTrue(result.getBoolean(4));
      assertEquals("value", result.getString(5));
      assertTrue(result.isNull(6));
      assertEquals("test", result.getArray(7).getString(0));
      assertEquals("value", result.getObject(8).getString("string"));
      assertTrue(result.isNull(9));
      assertTrue(result.isNull(10));
      assertTrue(result.isNull(11));
      assertTrue(result.isNull(12));
      assertTrue(result.isNull(13));
    }
  }

  @Nested
  class elements {
    @Test
    void shouldAccessAndModifyElements() {
      assertTrue(root.isEmpty());

      root.add(new JsonElement(1)).add(new JsonElement(3)).add(1, new JsonElement(2));

      assertEquals("[1,2,3]", root.toString());
      assertEquals(3, root.size());
      assertFalse(root.isEmpty());
      assertEquals(new JsonElement(2), root.get(1));

      assertSame(root, root.set(0, new JsonElement(5)));
      assertEquals(new JsonElement(2), root.remove(1));
      assertEquals("[5,3]", root.toString());
      assertThrows(IndexOutOfBoundsException.class, () -> root.get(2));

      root.clear();
      assertTrue(root.isEmpty());
    }

    @Test
    void shouldStoreNullAsJsonNull() {
      List<JsonElement> withNull = Arrays.asList(new JsonElement(1), null);

      root.add((JsonElement) null).add(0, null).add(1).set(2, null).addAll(withNull);

      assertEquals("[null,null,null,1,null]", root.toString());
      assertEquals("[1,null]", new JsonArray(withNull).toString());
    }

    @Test
    void addAll_shouldAppendOtherArrayOrItself() {
      root.add(1).addAll(new JsonArray().add(2));
      root.addAll(root).addAll(root.asList());

      assertEquals("[1,2,1,2,1,2,1,2]", root.toString());
    }

    @Test
    void shouldIterateAndStream() {
      root.add(1).add(2);
      int sum = 0;

      for (JsonElement element : root) {
        sum += element.asInt();
      }

      assertEquals(3, sum);
      assertEquals(List.of(1, 2), root.stream().map(JsonElement::asInt).toList());
    }

    @Test
    void views_shouldReflectChangesAndBeUnmodifiable() {
      List<JsonElement> list = root.asList();
      root.add(1);

      assertEquals(List.of(new JsonElement(1)), list);
      assertThrows(UnsupportedOperationException.class, () -> list.set(0, null));

      Iterator<JsonElement> iterator = root.iterator();
      iterator.next();
      assertThrows(UnsupportedOperationException.class, iterator::remove);
    }
  }

  @Nested
  class equality {
    @Test
    void shouldCompareElementsInOrder() {
      JsonArray one = new JsonArray().add(1).add(new JsonArray().add(2));
      JsonArray two = new JsonArray().add(1).add(new JsonArray().add(2));

      assertEquals(one, two);
      assertEquals(one.hashCode(), two.hashCode());
      assertEquals(new JsonElement(one), new JsonElement(two));
      assertNotEquals(new JsonArray().add(1).add(2), new JsonArray().add(2).add(1));
      assertNotEquals(one, null);
    }
  }

  @Nested
  class mapperMethods {
    @Test
    void add_shouldConvertWithMapper() {
      root.add(new TestPojo(1, "test"), TestPojo.JSON_MAPPER);

      assertEquals(1, root.getObject(0).getInt("value"));
      assertEquals("test", root.getObject(0).getString("value2"));
    }

    @Test
    void add_shouldAppendJsonNullForNullValue() {
      JsonArray result = root.add(null, TestPojo.JSON_MAPPER);

      assertSame(root, result);
      assertTrue(root.isNull(0));
    }

    @Test
    void getObject_shouldConvertWithMapper() {
      root.add(new TestPojo(1, "test"), TestPojo.JSON_MAPPER);

      assertEquals(new TestPojo(1, "test"), root.getObject(0, TestPojo.JSON_MAPPER));
      assertEquals(new TestPojo(1, "test"), root.getObjectOrNull(0, TestPojo.JSON_MAPPER));
    }

    @Test
    void getObjectOrNull_shouldReturnNullForJsonNull() {
      root.addNull();

      assertNull(root.getObjectOrNull(0, TestPojo.JSON_MAPPER));
    }

    @Test
    void getList_shouldConvertWithMapper() {
      List<TestPojo> expected = List.of(new TestPojo(1, "one"), new TestPojo(2, "two"));
      root.add(TestPojo.JSON_MAPPER.toJson(expected));

      assertEquals(expected, root.getList(0, TestPojo.JSON_MAPPER));
      assertEquals(expected, root.getListOrNull(0, TestPojo.JSON_MAPPER));
    }

    @Test
    void getListOrNull_shouldReturnNullForJsonNull() {
      root.addNull();

      assertNull(root.getListOrNull(0, TestPojo.JSON_MAPPER));
    }

    @Test
    void getList_shouldConvertWithFunction() {
      root.add(new JsonArray().add(1L).add(2L));

      assertEquals(List.of(1L, 2L), root.getList(0, JsonElement::asLong));
      assertEquals(List.of(1L, 2L), root.getListOrNull(0, JsonElement::asLong));
    }

    @Test
    void getList_withFunction_shouldThrowForWrongElementType() {
      root.add(new JsonArray().add(1L).add("two"));

      assertThrows(JsonElementTypeException.class, () -> root.getList(0, JsonElement::asLong));
    }

    @Test
    void getListOrNull_withFunction_shouldReturnNullForJsonNull() {
      root.addNull();

      assertNull(root.getListOrNull(0, JsonElement::asLong));
    }
  }
}
