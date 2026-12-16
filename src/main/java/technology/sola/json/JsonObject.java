package technology.sola.json;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import technology.sola.json.exception.JsonElementTypeException;
import technology.sola.json.exception.JsonNonFiniteNumberException;
import technology.sola.json.exception.JsonPointerException;
import technology.sola.json.mapper.JsonMapper;
import technology.sola.json.exception.JsonMissingKeyException;
import technology.sola.json.serializer.JsonSerializer;
import technology.sola.json.serializer.JsonSerializerConfig;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * JsonObject is a collection of {@link JsonElement}s associated with unique keys, kept in insertion order. It includes
 * methods for accessing members as various Java types.
 * <p>
 * Keys and values are never Java {@code null}. A {@code null} value is stored as {@link JsonElement#NULL}. Use
 * {@link #asMap()} when a {@link Map} is needed.
 */
@NullMarked
public class JsonObject {
  private final Map<String, JsonElement> members;

  /**
   * Constructs an empty {@link JsonObject} with the default initial capacity (16) and the default load factor (0.75).
   */
  public JsonObject() {
    members = new LinkedHashMap<>();
  }

  /**
   * Constructs an empty {@link JsonObject} with the specified initial capacity and the default load factor (0.75).
   *
   * @param initialCapacity the initial capacity
   * @throws IllegalArgumentException if the initial capacity is negative.
   */
  public JsonObject(int initialCapacity) {
    members = new LinkedHashMap<>(initialCapacity);
  }

  /**
   * Constructs an empty {@link JsonObject} with the specified initial capacity and the specified load factor.
   *
   * @param initialCapacity the initial capacity
   * @param loadFactor      the load factor
   * @throws IllegalArgumentException if the initial capacity is negative or the load factor is non-positive
   */
  public JsonObject(int initialCapacity, float loadFactor) {
    members = new LinkedHashMap<>(initialCapacity, loadFactor);
  }

  /**
   * @return the number of members in this {@link JsonObject}
   */
  public int size() {
    return members.size();
  }

  /**
   * @return true if this {@link JsonObject} has no members
   */
  public boolean isEmpty() {
    return members.isEmpty();
  }

  /**
   * Returns true if the key is present, including when its value is {@link JsonElementType#NULL}.
   *
   * @param key the key to check for
   * @return true if the key is present
   */
  public boolean containsKey(String key) {
    return members.containsKey(key);
  }

  /**
   * Returns the {@link JsonElement} for desired key or {@code null} if the key is not present.
   *
   * @param key the key of the {@link JsonElement} to return
   * @return the {@link JsonElement} or {@code null} if the key is not present
   */
  @Nullable
  public JsonElement get(String key) {
    return members.get(key);
  }

  /**
   * Returns the {@link JsonElement} at the specified JSON Pointer
   * (<a href="https://www.rfc-editor.org/rfc/rfc6901">RFC 6901</a>), relative to this {@link JsonObject}. For example
   * {@code at("/a/b/0")}. Within a key {@code ~} is written as {@code ~0} and {@code /} as {@code ~1}. An empty
   * pointer refers to this {@link JsonObject} itself.
   *
   * @param pointer the JSON Pointer
   * @return the {@link JsonElement} at the pointer
   * @throws JsonPointerException if the pointer has invalid syntax or there is no element at the pointer
   */
  public JsonElement at(String pointer) {
    return new JsonElement(this).at(pointer);
  }

  /**
   * Returns the {@link JsonElement} at the specified JSON Pointer, relative to this {@link JsonObject}, or {@code null}
   * if there is no element at the pointer. An element that is present with a JSON null value is returned as a
   * {@link JsonElement} of type {@link JsonElementType#NULL}. See {@link #at(String)} for the pointer syntax.
   *
   * @param pointer the JSON Pointer
   * @return the {@link JsonElement} at the pointer or {@code null} if there is none
   * @throws JsonPointerException if the pointer has invalid syntax
   */
  @Nullable
  public JsonElement atOrNull(String pointer) {
    return new JsonElement(this).atOrNull(pointer);
  }

  /**
   * Removes the member with specified key if it is present.
   *
   * @param key the key of the member to remove
   * @return the removed {@link JsonElement} or {@code null} if the key was not present
   */
  @Nullable
  public JsonElement remove(String key) {
    return members.remove(key);
  }

  /**
   * Removes all members from this {@link JsonObject}.
   */
  public void clear() {
    members.clear();
  }

  /**
   * Performs the action for each member of this {@link JsonObject} in insertion order.
   *
   * @param action the action to perform for each key and value
   */
  public void forEach(BiConsumer<? super String, ? super JsonElement> action) {
    members.forEach(action);
  }

  /**
   * Returns an unmodifiable view of the keys in this {@link JsonObject}. Later changes to this object are visible in it.
   *
   * @return the unmodifiable view of the keys
   */
  public Set<String> keySet() {
    return Collections.unmodifiableSet(members.keySet());
  }

  /**
   * Returns an unmodifiable {@link Map} view of this {@link JsonObject}. Later changes to this object are visible in it.
   *
   * @return the unmodifiable {@link Map} view
   */
  public Map<String, JsonElement> asMap() {
    return Collections.unmodifiableMap(members);
  }

  /**
   * Returns the {@link JsonObject} for the specified key.
   *
   * @param key the key of the {@link JsonObject} to be returned
   * @return the {@link JsonObject} to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_OBJECT}
   * @throws JsonMissingKeyException if the key is not present
   */
  public JsonObject getObject(String key) {
    return getRequired(key).asObject();
  }

  /**
   * Returns the {@link JsonObject} for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key          the key of the {@link JsonObject} to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the {@link JsonObject} to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_OBJECT}
   */
  public JsonObject getObject(String key, JsonObject defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asObject();
  }

  /**
   * Returns the {@link JsonObject} for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the {@link JsonObject} to be returned
   * @return the {@link JsonObject} to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_OBJECT}
   */
  @Nullable
  public JsonObject getObjectOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asObject();
  }

  /**
   * Returns the {@link JsonArray} for the specified key.
   *
   * @param key the key of the {@link JsonArray} to be returned
   * @return the {@link JsonArray} to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY}
   * @throws JsonMissingKeyException if the key is not present
   */
  public JsonArray getArray(String key) {
    return getRequired(key).asArray();
  }

  /**
   * Returns the {@link JsonArray} for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key the key of the {@link JsonArray} to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the {@link JsonArray} to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY}
   */
  public JsonArray getArray(String key, JsonArray defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asArray();
  }

  /**
   * Returns the {@link JsonArray} for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the {@link JsonArray} to be returned
   * @return the {@link JsonArray} to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY}
   */
  @Nullable
  public JsonArray getArrayOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asArray();
  }

  /**
   * Returns the object of type T for the specified key, converted from a {@link JsonObject} using the {@link JsonMapper}.
   *
   * @param key    the key of the object to be returned
   * @param mapper the {@code JsonMapper} used to convert the {@code JsonObject}
   * @param <T>    the type of the object
   * @return the converted object to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at key is not of type {@link JsonElementType#JSON_OBJECT}
   * @throws JsonMissingKeyException if the key is not present
   */
  public <T> T getObject(String key, JsonMapper<T> mapper) {
    return mapper.toObject(getObject(key));
  }

  /**
   * Returns the object of type T for the specified key, converted from a {@link JsonObject} using the {@link JsonMapper}.
   * Returns null if the key is missing or if the value is {@link JsonElementType#NULL}.
   *
   * @param key    the key of the object to be returned
   * @param mapper the {@code JsonMapper} used to convert the {@code JsonObject}
   * @param <T>    the type of the object
   * @return the converted object to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at key is not of type {@link JsonElementType#JSON_OBJECT}
   */
  @Nullable
  public <T> T getObjectOrNull(String key, JsonMapper<T> mapper) {
    var value = getObjectOrNull(key);

    return value == null ? null : mapper.toObject(value);
  }

  /**
   * Returns the {@link List} of type T for the specified key, converted from a {@link JsonArray} using the
   * {@link JsonMapper}. Each element of the {@code JsonArray} must be a {@link JsonObject}.
   *
   * @param key    the key of the list to be returned
   * @param mapper the {@code JsonMapper} used to convert each element
   * @param <T>    the type of the list elements
   * @return the converted list to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at key is not of type {@link JsonElementType#JSON_ARRAY} or an element is not of type {@link JsonElementType#JSON_OBJECT}
   * @throws JsonMissingKeyException if the key is not present
   */
  public <T> List<T> getList(String key, JsonMapper<T> mapper) {
    return mapper.toList(getArray(key));
  }

  /**
   * Returns the {@link List} of type T for the specified key, converted from a {@link JsonArray} using the
   * {@link JsonMapper}. Each element of the {@code JsonArray} must be a {@link JsonObject}. Returns null if the key is
   * missing or if the value is {@link JsonElementType#NULL}.
   *
   * @param key    the key of the list to be returned
   * @param mapper the {@code JsonMapper} used to convert each element
   * @param <T>    the type of the list elements
   * @return the converted list to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at key is not of type {@link JsonElementType#JSON_ARRAY} or an element is not of type {@link JsonElementType#JSON_OBJECT}
   */
  @Nullable
  public <T> List<T> getListOrNull(String key, JsonMapper<T> mapper) {
    var value = getArrayOrNull(key);

    return value == null ? null : mapper.toList(value);
  }

  /**
   * Returns the {@link List} of type T for the specified key, converted from a {@link JsonArray} by applying the
   * converter to each element. This works for arrays of any element type, for example
   * {@code getList("tags", JsonElement::asString)}.
   *
   * @param key       the key of the list to be returned
   * @param converter the function used to convert each {@link JsonElement}
   * @param <T>       the type of the list elements
   * @return the converted list to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at key is not of type {@link JsonElementType#JSON_ARRAY} or the converter rejects an element
   * @throws JsonMissingKeyException if the key is not present
   */
  public <T> List<T> getList(String key, Function<JsonElement, T> converter) {
    return getArray(key).toList(converter);
  }

  /**
   * Returns the {@link List} of type T for the specified key, converted from a {@link JsonArray} by applying the
   * converter to each element. Returns null if the key is missing or if the value is {@link JsonElementType#NULL}.
   *
   * @param key       the key of the list to be returned
   * @param converter the function used to convert each {@link JsonElement}
   * @param <T>       the type of the list elements
   * @return the converted list to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at key is not of type {@link JsonElementType#JSON_ARRAY} or the converter rejects an element
   */
  @Nullable
  public <T> List<T> getListOrNull(String key, Function<JsonElement, T> converter) {
    var value = getArrayOrNull(key);

    return value == null ? null : value.toList(converter);
  }

  /**
   * Returns the string for the specified key.
   *
   * @param key the key of the string to be returned
   * @return the string to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#STRING}
   * @throws JsonMissingKeyException if the key is not present
   */
  public String getString(String key) {
    return getRequired(key).asString();
  }

  /**
   * Returns the string for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key the key of the string to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the string to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#STRING}
   */
  public String getString(String key, String defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asString();
  }

  /**
   * Returns the string for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the string to be returned
   * @return the string to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#STRING}
   */
  @Nullable
  public String getStringOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asString();
  }

  /**
   * Returns the double for the specified key.
   *
   * @param key the key of the double to be returned
   * @return the double to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   * @throws JsonMissingKeyException if the key is not present
   */
  public double getDouble(String key) {
    return getRequired(key).asDouble();
  }

  /**
   * Returns the double for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key the key of the double to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the double to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  public double getDouble(String key, double defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asDouble();
  }

  /**
   * Returns the double for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the double to be returned
   * @return the double to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  @Nullable
  public Double getDoubleOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asDouble();
  }

  /**
   * Returns the float for the specified key.
   *
   * @param key the key of the float to be returned
   * @return the float to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   * @throws JsonMissingKeyException if the key is not present
   */
  public float getFloat(String key) {
    return getRequired(key).asFloat();
  }

  /**
   * Returns the float for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key the key of the float to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the float to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  public float getFloat(String key, float defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asFloat();
  }

  /**
   * Returns the float for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the float to be returned
   * @return the float to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  @Nullable
  public Float getFloatOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asFloat();
  }

  /**
   * Returns the integer for the specified key.
   *
   * @param key the key of the integer to be returned
   * @return the integer to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   * @throws ArithmeticException if the value does not fit in an int
   * @throws JsonMissingKeyException if the key is not present
   */
  public int getInt(String key) {
    return getRequired(key).asInt();
  }

  /**
   * Returns the integer for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key the key of the integer to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the integer to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   * @throws ArithmeticException if the value does not fit in an int
   */
  public int getInt(String key, int defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asInt();
  }

  /**
   * Returns the integer for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the integer to be returned
   * @return the integer to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   * @throws ArithmeticException if the value does not fit in an int
   */
  @Nullable
  public Integer getIntOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asInt();
  }

  /**
   * Returns the long for the specified key.
   *
   * @param key the key of the long to be returned
   * @return the long to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   * @throws JsonMissingKeyException if the key is not present
   */
  public long getLong(String key) {
    return getRequired(key).asLong();
  }

  /**
   * Returns the long for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key the key of the long to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the long to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   */
  public long getLong(String key, long defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asLong();
  }

  /**
   * Returns the long for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the long to be returned
   * @return the long to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   */
  @Nullable
  public Long getLongOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asLong();
  }

  /**
   * Returns the boolean for the specified key.
   *
   * @param key the key of the boolean to be returned
   * @return the boolean to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#BOOLEAN}
   * @throws JsonMissingKeyException if the key is not present
   */
  public boolean getBoolean(String key) {
    return getRequired(key).asBoolean();
  }

  /**
   * Returns the boolean for the specified key. The default value is returned if the key is missing or
   * if the value is {@link JsonElementType#NULL}.
   *
   * @param key the key of the boolean to be returned
   * @param defaultValue the default value to return if the key is missing or the value is {@link JsonElementType#NULL}
   * @return the boolean to which the specified key is mapped
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#BOOLEAN}
   */
  public boolean getBoolean(String key, boolean defaultValue) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return defaultValue;
    }

    return value.asBoolean();
  }

  /**
   * Returns the boolean for the specified key. Returns null if the key is missing or if the value
   * is {@link JsonElementType#NULL}.
   *
   * @param key the key of the boolean to be returned
   * @return the boolean to which the specified key is mapped or null if the key is missing or if the value is {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#BOOLEAN}
   */
  @Nullable
  public Boolean getBooleanOrNull(String key) {
    var value = get(key);

    if (value == null || value.isNull()) {
      return null;
    }

    return value.asBoolean();
  }

  /**
   * Returns true if {@link JsonElementType#NULL} is at a specified key.
   *
   * @param key the key to be checked
   * @return true if {@link JsonElementType#NULL} is at a specified key
   * @throws JsonMissingKeyException if the key is not present
   */
  public boolean isNull(String key) {
    return getRequired(key).isNull();
  }

  private JsonElement getRequired(String key) {
    JsonElement value = get(key);

    if (value == null) {
      throw new JsonMissingKeyException(key);
    }

    return value;
  }

  /**
   * Associates a {@link JsonElement} with a specified key. A {@code null} value is stored as
   * {@link JsonElement#NULL}.
   *
   * @param key   the key to associate the {@code JsonElement} with
   * @param value the {@code JsonElement} to associate
   * @return this
   * @throws NullPointerException if the key is null
   */
  public JsonObject put(String key, @Nullable JsonElement value) {
    Objects.requireNonNull(key, "key");
    members.put(key, value == null ? JsonElement.NULL : value);

    return this;
  }

  /**
   * Associates a {@link JsonObject} with a specified key.
   *
   * @param key   the key to associate the {@link JsonObject} with
   * @param value the {@link JsonObject} to associate
   * @return this
   */
  public JsonObject put(String key, @Nullable JsonObject value) {
    put(key, value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Associates a {@link JsonArray} with a specified key.
   *
   * @param key   the key to associate the {@link JsonArray} with
   * @param value the {@link JsonArray} to associate
   * @return this
   */
  public JsonObject put(String key, @Nullable JsonArray value) {
    put(key, value == null ? JsonElement.NULL :  new JsonElement(value));

    return this;
  }

  /**
   * Associates a string with a specified key.
   *
   * @param key   the key to associate the string with
   * @param value the string to associate
   * @return this
   */
  public JsonObject put(String key, @Nullable String value) {
    put(key, value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Associates an integer with a specified key.
   *
   * @param key the key to associate the integer with
   * @param value the integer to associate
   * @return this
   */
  public JsonObject put(String key, int value) {
    put(key, new JsonElement(value));

    return this;
  }

  /**
   * Associates an integer with a specified key.
   *
   * @param key   the key to associate the integer with
   * @param value the integer to associate
   * @return this
   */
  public JsonObject put(String key, @Nullable Integer value) {
    put(key, value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Associates a {@code long} with a specified key.
   *
   * @param key the key to associate the long with
   * @param value the long to associate
   * @return this
   */
  public JsonObject put(String key, long value) {
    put(key, new JsonElement(value));

    return this;
  }

  /**
   * Associates a {@code long} with a specified key.
   *
   * @param key   the key to associate the long with
   * @param value the long to associate
   * @return this
   */
  public JsonObject put(String key, @Nullable Long value) {
    put(key, value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Associates a double with a specified key.
   *
   * @param key the key to associate the double with
   * @param value the double to associate
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonObject put(String key, double value) {
    put(key, new JsonElement(value));

    return this;
  }

  /**
   * Associates a double with a specified key.
   *
   * @param key   the key to associate the double with
   * @param value the double to associate
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonObject put(String key, @Nullable Double value) {
    put(key, value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Associates a float with a specified key.
   *
   * @param key the key to associate the float with
   * @param value the float to associate
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonObject put(String key, float value) {
    put(key, new JsonElement(value));

    return this;
  }

  /**
   * Associates a float with a specified key.
   *
   * @param key   the key to associate the float with
   * @param value the float to associate
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonObject put(String key, @Nullable Float value) {
    put(key, value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Associates a boolean with a specified key.
   *
   * @param key the key to associate the boolean with
   * @param value the boolean to associate
   * @return this
   */
  public JsonObject put(String key, boolean value) {
    put(key, new JsonElement(value));

    return this;
  }

  /**
   * Associates a boolean with a specified key.
   *
   * @param key   the key to associate the boolean with
   * @param value the boolean to associate
   * @return this
   */
  public JsonObject put(String key, @Nullable Boolean value) {
    put(key, value == null ? JsonElement.NULL : (value ? JsonElement.TRUE : JsonElement.FALSE));

    return this;
  }

  /**
   * Puts {@link JsonElement} of type {@link JsonElementType#NULL} into this {@link JsonObject}.
   *
   * @param key the key to put a NULL JSON value into
   * @return this
   */
  public JsonObject putNull(String key) {
    put(key, JsonElement.NULL);

    return this;
  }

  /**
   * Associates an object of type T, converted to a {@link JsonObject} using the {@link JsonMapper}, with a specified
   * key. A {@code null} value is stored as {@link JsonElement#NULL}.
   *
   * @param key    the key to associate the object with
   * @param value  the object to convert and associate
   * @param mapper the {@code JsonMapper} used to convert the object
   * @param <T>    the type of the object
   * @return this
   */
  public <T> JsonObject put(String key, @Nullable T value, JsonMapper<T> mapper) {
    return put(key, value == null ? null : mapper.toJson(value));
  }

  /**
   * Deep merges this {@link JsonObject} with another resulting in a new {@code JsonObject}. Neither object is modified.
   * <ol>
   *   <li>If the key in both and each value is an object, then it will recursively merge and add to the result</li>
   *   <li>If the key in both and each value is not an object, a value from the right is added to the result</li>
   *   <li>If the key is in this only, then this value is added to the result</li>
   *   <li>If the key is in other only, then other value is added to the result</li>
   * </ol>
   * This does not create a deep copy of nested arrays and objects.
   *
   * @param other the object to merge with
   * @return a new {@code JsonObject} with merged properties
   */
  public JsonObject deepMerge(JsonObject other) {
    JsonObject result = new JsonObject();

    forEach((key, value) -> {
      var otherValue = other.get(key);

      // add in any unique keys from this object
      if (otherValue == null) {
        result.put(key, value);
      } else {
        // nested merge if value in both is an object
        if (value.getType() == JsonElementType.JSON_OBJECT && otherValue.getType() == JsonElementType.JSON_OBJECT) {
          result.put(key, value.asObject().deepMerge(otherValue.asObject()));
        } else {
          result.put(key, otherValue);
        }
      }
    });

    // add in any unique keys from the other object
    other.forEach((key, value) -> {
      var thisValue = this.get(key);

      if (thisValue == null) {
        result.put(key, value);
      }
    });

    return result;
  }

  @Override
  public boolean equals(@Nullable Object other) {
    return this == other || other instanceof JsonObject otherJsonObject && members.equals(otherJsonObject.members);
  }

  @Override
  public int hashCode() {
    return members.hashCode();
  }

  /**
   * Formats this {@link JsonObject} as a string with no indentation.
   *
   * @return formatted JSON string
   */
  @Override
  public String toString() {
    return toString(0);
  }

  /**
   * Formats this {@link JsonObject} as a string with specified spaces for indentation.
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
}
