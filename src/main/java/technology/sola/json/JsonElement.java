package technology.sola.json;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import technology.sola.json.exception.JsonElementTypeException;
import technology.sola.json.exception.JsonNonFiniteNumberException;
import technology.sola.json.exception.JsonPointerException;
import technology.sola.json.serializer.JsonSerializer;
import technology.sola.json.serializer.JsonSerializerConfig;

import java.util.Objects;

/**
 * JsonElement represents any valid JSON value. Valid JSON values include {@link JsonObject}, {@link JsonArray}, string,
 * number, true, false, and null.
 */
@NullMarked
public class JsonElement {
  /**
   * Represents the JSON null value.
   */
  public static final JsonElement NULL = new JsonElement();
  /**
   * Represents the JSON true value.
   */
  public static final JsonElement TRUE = new JsonElement(Boolean.TRUE);
  /**
   * Represents the JSON false value.
   */
  public static final JsonElement FALSE = new JsonElement(Boolean.FALSE);
  private final JsonElementType type;
  @Nullable private final Object value;

  /**
   * Creates a JsonElement with type {@link JsonElementType#LONG} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   */
  public JsonElement(@Nullable Integer value) {
    type = value == null ? JsonElementType.NULL : JsonElementType.LONG;
    this.value = value;
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#LONG} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   */
  public JsonElement(@Nullable Long value) {
    type = value == null ? JsonElementType.NULL : JsonElementType.LONG;
    this.value = value;
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#DOUBLE} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonElement(@Nullable Float value) {
    if (value != null && !Float.isFinite(value)) {
      throw new JsonNonFiniteNumberException(value);
    }

    type = value == null ? JsonElementType.NULL : JsonElementType.DOUBLE;
    this.value = value;
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#DOUBLE} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonElement(@Nullable Double value) {
    if (value != null && !Double.isFinite(value)) {
      throw new JsonNonFiniteNumberException(value);
    }

    type = value == null ? JsonElementType.NULL : JsonElementType.DOUBLE;
    this.value = value;
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#STRING} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   */
  public JsonElement(@Nullable String value) {
    type = value == null ? JsonElementType.NULL : JsonElementType.STRING;
    this.value = value;
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#JSON_OBJECT} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   */
  public JsonElement(@Nullable JsonObject value) {
    type = value == null ? JsonElementType.NULL : JsonElementType.JSON_OBJECT;
    this.value = value;
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#JSON_ARRAY} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   */
  public JsonElement(@Nullable JsonArray value) {
    type = value == null ? JsonElementType.NULL : JsonElementType.JSON_ARRAY;
    this.value = value;
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#BOOLEAN} if value is non-null or {@link JsonElementType#NULL}
   * if null.
   *
   * @param value the value of the JsonElement
   */
  public JsonElement(@Nullable Boolean value) {
    type = value == null ? JsonElementType.NULL : JsonElementType.BOOLEAN;
    this.value = value;
  }

  /**
   * Returns this JsonElement's value as a boolean if its type is {@link JsonElementType#BOOLEAN} or else throws
   * {@link JsonElementTypeException}.
   *
   * @return value as boolean
   */
  public boolean asBoolean() {
    assertType(JsonElementType.BOOLEAN);
    return (boolean) this.value;
  }

  /**
   * Returns this JsonElement's value as an int if its type is {@link JsonElementType#LONG} or else throws
   * {@link JsonElementTypeException}.
   *
   * @return value as int
   * @throws ArithmeticException if the value does not fit in an int
   */
  public int asInt() {
    assertType(JsonElementType.LONG);
    return Math.toIntExact(((Number) this.value).longValue());
  }

  /**
   * Returns this JsonElement's value as a long if its type is {@link JsonElementType#LONG} or else throws
   * {@link JsonElementTypeException}.
   *
   * @return value as long
   */
  public long asLong() {
    assertType(JsonElementType.LONG);
    return ((Number) this.value).longValue();
  }

  /**
   * Returns this JsonElement's value as a float if its type is {@link JsonElementType#DOUBLE} or
   * {@link JsonElementType#LONG} or else throws {@link JsonElementTypeException}. Large {@code LONG} values may lose
   * precision.
   *
   * @return value as float
   */
  public float asFloat() {
    assertNumberType();
    return ((Number) this.value).floatValue();
  }

  /**
   * Returns this JsonElement's value as a double if its type is {@link JsonElementType#DOUBLE} or
   * {@link JsonElementType#LONG} or else throws {@link JsonElementTypeException}. {@code LONG} values larger in
   * magnitude than 2<sup>53</sup> may lose precision.
   *
   * @return value as double
   */
  public double asDouble() {
    assertNumberType();
    return ((Number) this.value).doubleValue();
  }

  /**
   * Returns this JsonElement's value as a String if its type is {@link JsonElementType#STRING} or else throws
   * {@link JsonElementTypeException}.
   *
   * @return value as String
   */
  public String asString() {
    assertType(JsonElementType.STRING);
    return (String) this.value;
  }

  /**
   * Returns this JsonElement's value as a {@link JsonObject} if its type is {@link JsonElementType#JSON_OBJECT} or else throws
   * {@link JsonElementTypeException}.
   *
   * @return value as {@code JsonObject}
   */
  public JsonObject asObject() {
    assertType(JsonElementType.JSON_OBJECT);
    return (JsonObject) this.value;
  }

  /**
   * Returns this JsonElement's value as a {@link JsonArray} if its type is {@link JsonElementType#JSON_ARRAY} or else throws
   * {@link JsonElementTypeException}.
   *
   * @return value as {@code JsonArray}
   */
  public JsonArray asArray() {
    assertType(JsonElementType.JSON_ARRAY);
    return (JsonArray) this.value;
  }

  /**
   * Returns the {@link JsonElement} at the specified JSON Pointer
   * (<a href="https://www.rfc-editor.org/rfc/rfc6901">RFC 6901</a>), relative to this {@link JsonElement}. For example
   * {@code at("/a/b/0")}. Within a key {@code ~} is written as {@code ~0} and {@code /} as {@code ~1}. An empty
   * pointer refers to this {@link JsonElement} itself.
   *
   * @param pointer the JSON Pointer
   * @return the {@link JsonElement} at the pointer
   * @throws JsonPointerException if the pointer has invalid syntax or there is no element at the pointer
   */
  public JsonElement at(String pointer) {
    JsonElement jsonElement = atOrNull(pointer);

    if (jsonElement == null) {
      throw new JsonPointerException(pointer, "does not resolve to an element");
    }

    return jsonElement;
  }

  /**
   * Returns the {@link JsonElement} at the specified JSON Pointer, relative to this {@link JsonElement}, or {@code null}
   * if there is no element at the pointer. An element that is present with a JSON null value is returned as a
   * {@link JsonElement} of type {@link JsonElementType#NULL}. See {@link #at(String)} for the pointer syntax.
   *
   * @param pointer the JSON Pointer
   * @return the {@link JsonElement} at the pointer or {@code null} if there is none
   * @throws JsonPointerException if the pointer has invalid syntax
   */
  @Nullable
  public JsonElement atOrNull(String pointer) {
    return JsonPointer.resolve(this, pointer);
  }

  /**
   * @return true if this JsonElement's type is {@link JsonElementType#NULL}
   */
  public boolean isNull() {
    return type == JsonElementType.NULL;
  }

  /**
   * @return true if this JsonElement's type is {@link JsonElementType#JSON_OBJECT}
   */
  public boolean isObject() {
    return type == JsonElementType.JSON_OBJECT;
  }

  /**
   * @return true if this JsonElement's type is {@link JsonElementType#JSON_ARRAY}
   */
  public boolean isArray() {
    return type == JsonElementType.JSON_ARRAY;
  }

  /**
   * @return true if this JsonElement's type is {@link JsonElementType#STRING}
   */
  public boolean isString() {
    return type == JsonElementType.STRING;
  }

  /**
   * @return true if this JsonElement's type is {@link JsonElementType#LONG} or {@link JsonElementType#DOUBLE}
   */
  public boolean isNumber() {
    return type == JsonElementType.LONG || type == JsonElementType.DOUBLE;
  }

  /**
   * @return true if this JsonElement's type is {@link JsonElementType#BOOLEAN}
   */
  public boolean isBoolean() {
    return type == JsonElementType.BOOLEAN;
  }

  /**
   * @return the type of this JsonElement
   */
  public JsonElementType getType() {
    return type;
  }

  /**
   * Formats this {@link JsonElement} as a string with no indentation.
   *
   * @return formatted JSON string
   */
  @Override
  public String toString() {
    return toString(0);
  }

  /**
   * Formats this {@link JsonElement} as a string with specified spaces for indentation.
   *
   * @param spaces the spaces for each indentation
   * @return formatted JSON string with spaces for indentation
   */
  public String toString(int spaces) {
    JsonSerializer jsonSerializer = new JsonSerializer(
      new JsonSerializerConfig(spaces)
    );

    return jsonSerializer.serialize(this);
  }

  /**
   * Compares this JsonElement to another object for equality. Two JsonElements are equal if they have the same
   * {@link JsonElementType} and equal values. Values are compared as follows:
   * <ul>
   *   <li>{@link JsonElementType#LONG} values are compared numerically, so an element created from an {@code Integer}
   *   equals one created from a {@code Long} with the same value</li>
   *   <li>{@link JsonElementType#DOUBLE} values are compared by their {@code double} value using {@link Double#equals}
   *   semantics, so an element created from a {@code Float} equals one created from a {@code Double} only when the
   *   float widens to exactly that double</li>
   *   <li>{@link JsonObject} values are compared as maps (member order does not matter) and {@link JsonArray} values
   *   are compared as lists (element order matters), recursively</li>
   * </ul>
   * A {@link JsonElementType#LONG} element is never equal to a {@link JsonElementType#DOUBLE} element, even if they
   * represent the same number.
   *
   * @param other the object to compare to
   * @return true if the objects are equal
   */
  @Override
  public boolean equals(@Nullable Object other) {
    if (this == other) {
      return true;
    }

    if (!(other instanceof JsonElement otherJsonElement) || type != otherJsonElement.type) {
      return false;
    }

    return switch (type) {
      case NULL -> true;
      case LONG -> ((Number) value).longValue() == ((Number) otherJsonElement.value).longValue();
      case DOUBLE -> Double.compare(((Number) value).doubleValue(), ((Number) otherJsonElement.value).doubleValue()) == 0;
      default -> Objects.equals(value, otherJsonElement.value);
    };
  }

  @Override
  public int hashCode() {
    int valueHash = switch (type) {
      case NULL -> 0;
      case LONG -> Long.hashCode(((Number) value).longValue());
      case DOUBLE -> Double.hashCode(((Number) value).doubleValue());
      default -> Objects.hashCode(value);
    };

    return 31 * type.ordinal() + valueHash;
  }

  private void assertNumberType() {
    if (type != JsonElementType.DOUBLE && type != JsonElementType.LONG) {
      throw new JsonElementTypeException(JsonElementType.DOUBLE, type);
    }
  }

  private void assertType(JsonElementType assertionType) {
    if (type != assertionType) {
      throw new JsonElementTypeException(assertionType, type);
    }
  }

  /**
   * Creates a JsonElement with type {@link JsonElementType#NULL}.
   */
  private JsonElement() {
    type = JsonElementType.NULL;
    value = null;
  }
}
