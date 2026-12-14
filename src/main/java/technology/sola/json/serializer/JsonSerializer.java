package technology.sola.json.serializer;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.JsonArray;
import technology.sola.json.JsonElement;
import technology.sola.json.JsonObject;

/**
 * JsonSerializer contains methods for serializing {@link JsonElement}s, {@link JsonObject}s and {@link JsonArray}s.
 */
@NullMarked
public class JsonSerializer {
  private final JsonSerializerConfig config;

  /**
   * Creates an instance of JsonSerializer with desired {@link JsonSerializerConfig}.
   *
   * @param config the configuration for the serializer
   */
  public JsonSerializer(JsonSerializerConfig config) {
    this.config = config;
  }

  /**
   * Serializes a {@link JsonElement} to a String using the current {@link JsonSerializerConfig}.
   *
   * @param jsonElement the {@code JsonElement} to serialize
   * @return the serialized JSON string
   */
  public String serialize(JsonElement jsonElement) {
    StringBuilder stringBuilder = new StringBuilder();

    appendJsonElement(stringBuilder, jsonElement, 0);

    return stringBuilder.toString();
  }

  /**
   * Serializes a {@link JsonObject} to a String using the current {@link JsonSerializerConfig}.
   *
   * @param jsonObject the {@code JsonObject} to serialize
   * @return the serialized JSON string
   */
  public String serialize(JsonObject jsonObject) {
    StringBuilder stringBuilder = new StringBuilder();

    appendJsonObject(stringBuilder, jsonObject, 0);

    return stringBuilder.toString();
  }

  /**
   * Serializes a {@link JsonArray} to a String using the current {@link JsonSerializerConfig}.
   *
   * @param jsonArray the {@code JsonArray} to serialize
   * @return the serialized JSON string
   */
  public String serialize(JsonArray jsonArray) {
    StringBuilder stringBuilder = new StringBuilder();

    appendJsonArray(stringBuilder, jsonArray, 0);

    return stringBuilder.toString();
  }

  private void appendJsonElement(StringBuilder stringBuilder, JsonElement jsonElement, int depth) {
    switch (jsonElement.getType()) {
      case STRING -> stringBuilder.append("\"").append(escapeNonUnicode(jsonElement.asString())).append("\"");
      case NULL -> stringBuilder.append("null");
      case JSON_ARRAY -> appendJsonArray(stringBuilder, jsonElement.asArray(), depth);
      case JSON_OBJECT -> appendJsonObject(stringBuilder, jsonElement.asObject(), depth);
      case LONG -> stringBuilder.append(jsonElement.asLong());
      case DOUBLE -> stringBuilder.append(jsonElement.asDouble());
      case BOOLEAN -> stringBuilder.append(jsonElement.asBoolean());
    }
  }

  private String escapeNonUnicode(String s) {
    StringBuilder escaped = null;

    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i);
      String replacement = switch (c) {
        case '\\' -> "\\\\";
        case '"' -> "\\\"";
        case '\t' -> "\\t";
        case '\b' -> "\\b";
        case '\n' -> "\\n";
        case '\r' -> "\\r";
        case '\f' -> "\\f";
        // line separator and paragraph separator
        case '\u2028', '\u2029' -> String.format("\\u%04x", (int) c);
        default -> c < 0x20 || isLoneSurrogate(s, i) ? String.format("\\u%04x", (int) c) : null;
      };

      if (replacement != null) {
        if (escaped == null) {
          escaped = new StringBuilder(s.length() + 16).append(s, 0, i);
        }
        escaped.append(replacement);
      } else if (escaped != null) {
        escaped.append(c);
      }
    }

    return escaped == null ? s : escaped.toString();
  }

  private boolean isLoneSurrogate(String s, int i) {
    char c = s.charAt(i);

    if (Character.isHighSurrogate(c)) {
      return i + 1 >= s.length() || !Character.isLowSurrogate(s.charAt(i + 1));
    }

    if (Character.isLowSurrogate(c)) {
      return i == 0 || !Character.isHighSurrogate(s.charAt(i - 1));
    }

    return false;
  }

  private void appendJsonObject(StringBuilder stringBuilder, JsonObject jsonObject, int depth) {
    stringBuilder.append("{");

    String separator = config.spaces() > 0 ? ": " : ":";

    jsonObject.forEach((key, value) -> {
      appendNewLine(stringBuilder, depth);

      stringBuilder.append("\"").append(escapeNonUnicode(key)).append("\"").append(separator);
      appendJsonElement(stringBuilder, value, depth + 1);
      stringBuilder.append(",");
    });

    appendCloseObjectOrArray(stringBuilder, depth, jsonObject.size(), "}");
  }

  private void appendJsonArray(StringBuilder stringBuilder, JsonArray jsonArray, int depth) {
    stringBuilder.append("[");

    jsonArray.forEach(item -> {
      appendNewLine(stringBuilder, depth);
      appendJsonElement(stringBuilder, item, depth + 1);
      stringBuilder.append(",");
    });

    appendCloseObjectOrArray(stringBuilder, depth, jsonArray.size(), "]");
  }

  private void appendNewLine(StringBuilder stringBuilder, int depth) {
    if (config.spaces() > 0) {
      stringBuilder.append("\n");
      stringBuilder.append(" ".repeat(config.spaces() * (depth + 1)));
    }
  }

  private void appendCloseObjectOrArray(StringBuilder stringBuilder, int depth, int size, String closeCharacter) {
    if (stringBuilder.charAt(stringBuilder.length() - 1) == ',') {
      stringBuilder.deleteCharAt(stringBuilder.length() - 1);
    }
    if (config.spaces() > 0 && size > 0) {
      stringBuilder.append("\n");
      stringBuilder.append(" ".repeat(config.spaces() * depth));
    }
    stringBuilder.append(closeCharacter);
  }
}
