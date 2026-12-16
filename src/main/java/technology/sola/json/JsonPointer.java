package technology.sola.json;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import technology.sola.json.exception.JsonPointerException;

/**
 * Resolves JSON Pointers as defined by <a href="https://www.rfc-editor.org/rfc/rfc6901">RFC 6901</a>.
 */
@NullMarked
final class JsonPointer {
  /**
   * Resolves the pointer starting from the root element.
   *
   * @param root    the {@link JsonElement} to start from
   * @param pointer the JSON Pointer
   * @return the resolved {@link JsonElement} or {@code null} if there is no element at the pointer
   * @throws JsonPointerException if the pointer has invalid syntax
   */
  @Nullable
  static JsonElement resolve(JsonElement root, String pointer) {
    validate(pointer);

    if (pointer.isEmpty()) {
      return root;
    }

    JsonElement current = root;

    // negative limit keeps trailing empty tokens, which are valid references to the empty key
    for (String token : pointer.substring(1).split("/", -1)) {
      current = switch (current.getType()) {
        case JSON_OBJECT -> current.asObject().get(unescape(token));
        case JSON_ARRAY -> getArrayElement(current.asArray(), token);
        default -> null;
      };

      if (current == null) {
        return null;
      }
    }

    return current;
  }

  private static void validate(String pointer) {
    if (!pointer.isEmpty() && pointer.charAt(0) != '/') {
      throw new JsonPointerException(pointer, "must be empty or start with '/'");
    }

    for (int i = pointer.indexOf('~'); i >= 0; i = pointer.indexOf('~', i + 1)) {
      char escaped = i + 1 < pointer.length() ? pointer.charAt(i + 1) : '\0';

      if (escaped != '0' && escaped != '1') {
        throw new JsonPointerException(pointer, "must only use '~' as part of '~0' or '~1'");
      }
    }
  }

  private static String unescape(String token) {
    // order matters so that "~01" becomes "~1" instead of "/"
    return token.replace("~1", "/").replace("~0", "~");
  }

  @Nullable
  private static JsonElement getArrayElement(JsonArray jsonArray, String token) {
    // at most 10 digits, which is enough for any int and always fits in a long
    if (!token.matches("0|[1-9][0-9]{0,9}")) {
      return null;
    }

    long index = Long.parseLong(token);

    return index < jsonArray.size() ? jsonArray.get((int) index) : null;
  }

  private JsonPointer() {
  }
}
