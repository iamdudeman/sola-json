package technology.sola.json;

import org.junit.jupiter.api.Test;
import technology.sola.json.exception.JsonPointerException;

import static org.junit.jupiter.api.Assertions.*;

class JsonPointerTest {
  @Test
  void shouldResolveRfc6901Examples() {
    JsonElement root = new SolaJson().parse("""
      {
        "foo": ["bar", "baz"],
        "": 0,
        "a/b": 1,
        "c%d": 2,
        "e^f": 3,
        "g|h": 4,
        "i\\\\j": 5,
        "k\\"l": 6,
        " ": 7,
        "m~n": 8
      }
      """);

    assertSame(root, root.at(""));
    assertEquals(new JsonArray().add("bar").add("baz"), root.at("/foo").asArray());
    assertEquals("bar", root.at("/foo/0").asString());
    assertEquals(0, root.at("/").asInt());
    assertEquals(1, root.at("/a~1b").asInt());
    assertEquals(2, root.at("/c%d").asInt());
    assertEquals(3, root.at("/e^f").asInt());
    assertEquals(4, root.at("/g|h").asInt());
    assertEquals(5, root.at("/i\\j").asInt());
    assertEquals(6, root.at("/k\"l").asInt());
    assertEquals(7, root.at("/ ").asInt());
    assertEquals(8, root.at("/m~0n").asInt());
  }

  @Test
  void shouldResolveFromObjectAndArray() {
    JsonArray array = new JsonArray().add(new JsonObject().put("c", "value"));
    JsonObject object = new JsonObject().put("a", new JsonObject().put("b", array));

    assertEquals("value", object.at("/a/b/0/c").asString());
    assertEquals("value", object.atOrNull("/a/b/0/c").asString());
    assertSame(object, object.at("").asObject());

    assertEquals("value", array.at("/0/c").asString());
    assertEquals("value", array.atOrNull("/0/c").asString());
    assertSame(array, array.at("").asArray());
  }

  @Test
  void shouldUnescapeInCorrectOrder() {
    assertEquals(1, new JsonObject().put("~1", 1).at("/~01").asInt());
  }

  @Test
  void shouldKeepEmptyTokens() {
    JsonObject root = new JsonObject().put("a", new JsonObject().put("", new JsonObject().put("", 1)));

    assertEquals(1, root.at("/a//").asInt());
  }

  @Test
  void shouldUseNumericTokenAsKeyForObjects() {
    assertEquals(1, new JsonObject().put("01", 1).at("/01").asInt());
  }

  @Test
  void whenValueIsJsonNull_shouldReturnNullElement() {
    JsonObject root = new JsonObject().putNull("a");

    assertTrue(root.at("/a").isNull());
    assertEquals(JsonElement.NULL, root.atOrNull("/a"));
  }

  @Test
  void whenNotResolved_shouldThrowOrReturnNull() {
    JsonObject root = new JsonObject()
      .put("array", new JsonArray().add(1).add(2))
      .put("string", "value")
      .putNull("null");
    String[] pointers = {
      "/missing", "/missing/a", "/string/a", "/null/a", "/array/2", "/array/-", "/array/-1", "/array/+1", "/array/01",
      "/array/", "/array/a", "/array/4294967296", "/array/99999999999999999999"
    };

    for (String pointer : pointers) {
      assertNull(root.atOrNull(pointer), pointer);

      var exception = assertThrows(JsonPointerException.class, () -> root.at(pointer), pointer);
      assertEquals(pointer, exception.getPointer());
    }
  }

  @Test
  void whenInvalidSyntax_shouldThrow() {
    JsonObject root = new JsonObject().put("a", 1);

    for (String pointer : new String[]{"a", "#/a", "/~", "/a~", "/~2", "/missing/~2"}) {
      assertThrows(JsonPointerException.class, () -> root.at(pointer), pointer);
      assertThrows(JsonPointerException.class, () -> root.atOrNull(pointer), pointer);
    }
  }
}
