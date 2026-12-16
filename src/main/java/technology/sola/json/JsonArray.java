package technology.sola.json;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import technology.sola.json.exception.JsonElementTypeException;
import technology.sola.json.exception.JsonNonFiniteNumberException;
import technology.sola.json.exception.JsonPointerException;
import technology.sola.json.mapper.JsonMapper;
import technology.sola.json.serializer.JsonSerializer;
import technology.sola.json.serializer.JsonSerializerConfig;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * JsonArray is an array of {@link JsonElement}s. It includes methods for accessing members as various
 * Java types.
 * <p>
 * Elements are never Java {@code null}. A {@code null} element is stored as {@link JsonElement#NULL}. Use
 * {@link #asList()} when a {@link List} is needed.
 */
@NullMarked
public class JsonArray implements Iterable<JsonElement> {
  private final List<JsonElement> elements;

  /**
   * Constructs an empty {@link JsonArray} with an initial capacity of ten.
   */
  public JsonArray() {
    elements = new ArrayList<>();
  }

  /**
   * Constructs an empty {@link JsonArray} with specified initial capacity.
   *
   * @param initialCapacity the initial capacity of the list
   * @throws IllegalArgumentException if specified, initial capacity is negative
   */
  public JsonArray(int initialCapacity) {
    elements = new ArrayList<>(initialCapacity);
  }

  /**
   * Constructs a {@link JsonArray} containing the elements of the specified collection, in the order they are returned by
   * the collection's iterator. Any {@code null} elements are stored as {@link JsonElement#NULL}.
   *
   * @param jsonElements the collection whose elements are to be placed into this {@link JsonArray}
   * @throws NullPointerException if the specified collection is null
   */
  public JsonArray(Collection<? extends @Nullable JsonElement> jsonElements) {
    elements = new ArrayList<>(jsonElements.size());

    for (JsonElement jsonElement : jsonElements) {
      elements.add(nullToJsonNull(jsonElement));
    }
  }

  /**
   * @return the number of elements in this {@link JsonArray}
   */
  public int size() {
    return elements.size();
  }

  /**
   * @return true if this {@link JsonArray} has no elements
   */
  public boolean isEmpty() {
    return elements.isEmpty();
  }

  /**
   * Returns the {@link JsonElement} at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the {@link JsonElement} to return
   * @return the {@link JsonElement} at specified index
   * @throws IndexOutOfBoundsException if the index is out of range
   */
  public JsonElement get(int index) {
    return elements.get(index);
  }

  /**
   * Replaces the {@link JsonElement} at the specified position in this {@link JsonArray}. A {@code null} element is
   * stored as {@link JsonElement#NULL}.
   *
   * @param index   the index of the {@link JsonElement} to replace
   * @param element the {@link JsonElement} to store
   * @return this
   * @throws IndexOutOfBoundsException if the index is out of range
   */
  public JsonArray set(int index, @Nullable JsonElement element) {
    elements.set(index, nullToJsonNull(element));

    return this;
  }

  /**
   * Returns the {@link JsonElement} at the specified JSON Pointer
   * (<a href="https://www.rfc-editor.org/rfc/rfc6901">RFC 6901</a>), relative to this {@link JsonArray}. For example
   * {@code at("/0/a")}. Within a key {@code ~} is written as {@code ~0} and {@code /} as {@code ~1}. An empty
   * pointer refers to this {@link JsonArray} itself.
   *
   * @param pointer the JSON Pointer
   * @return the {@link JsonElement} at the pointer
   * @throws JsonPointerException if the pointer has invalid syntax or there is no element at the pointer
   */
  public JsonElement at(String pointer) {
    return new JsonElement(this).at(pointer);
  }

  /**
   * Returns the {@link JsonElement} at the specified JSON Pointer, relative to this {@link JsonArray}, or {@code null}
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
   * Removes the {@link JsonElement} at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the {@link JsonElement} to remove
   * @return the removed {@link JsonElement}
   * @throws IndexOutOfBoundsException if the index is out of range
   */
  public JsonElement remove(int index) {
    return elements.remove(index);
  }

  /**
   * Removes all elements from this {@link JsonArray}.
   */
  public void clear() {
    elements.clear();
  }

  /**
   * Returns a read-only iterator over the elements in this {@link JsonArray}.
   *
   * @return the iterator, which does not support {@link Iterator#remove()}
   */
  @Override
  public Iterator<JsonElement> iterator() {
    return asList().iterator();
  }

  /**
   * @return a sequential {@link Stream} of the elements in this {@link JsonArray}
   */
  public Stream<JsonElement> stream() {
    return elements.stream();
  }

  /**
   * Returns an unmodifiable {@link List} view of this {@link JsonArray}. Later changes to this array are visible in it.
   *
   * @return the unmodifiable {@link List} view
   */
  public List<JsonElement> asList() {
    return Collections.unmodifiableList(elements);
  }

  /**
   * Returns the {@link JsonObject} at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the {@link JsonObject} to return
   * @return the {@link JsonObject} at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_OBJECT}
   */
  public JsonObject getObject(int index) {
    return get(index).asObject();
  }

  /**
   * Returns the {@link JsonObject} at the specified position in this {@link JsonArray}. If the {@link JsonElement} at
   * index is {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the {@link JsonObject} to return
   * @return the {@link JsonObject} at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_OBJECT}
   */
  @Nullable
  public JsonObject getObjectOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asObject();
  }

  /**
   * Returns the {@link JsonArray} at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the {@link JsonArray} to return
   * @return the {@link JsonArray} at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY}
   */
  public JsonArray getArray(int index) {
    return get(index).asArray();
  }

  /**
   * Returns the {@link JsonArray} at the specified position in this {@link JsonArray}. If the {@link JsonElement} at
   * index is {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the {@link JsonArray} to return
   * @return the {@link JsonArray} at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY}
   */
  @Nullable
  public JsonArray getArrayOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asArray();
  }

  /**
   * Returns the object of type T at the specified position in this {@link JsonArray}, converted from a
   * {@link JsonObject} using the {@link JsonMapper}.
   *
   * @param index  the index of the object to return
   * @param mapper the {@code JsonMapper} used to convert the {@code JsonObject}
   * @param <T>    the type of the object
   * @return the converted object at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_OBJECT}
   */
  public <T> T getObject(int index, JsonMapper<T> mapper) {
    return mapper.toObject(getObject(index));
  }

  /**
   * Returns the object of type T at the specified position in this {@link JsonArray}, converted from a
   * {@link JsonObject} using the {@link JsonMapper}. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index  the index of the object to return
   * @param mapper the {@code JsonMapper} used to convert the {@code JsonObject}
   * @param <T>    the type of the object
   * @return the converted object at specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_OBJECT}
   */
  @Nullable
  public <T> T getObjectOrNull(int index, JsonMapper<T> mapper) {
    var value = getObjectOrNull(index);

    return value == null ? null : mapper.toObject(value);
  }

  /**
   * Returns the {@link List} of type T at the specified position in this {@link JsonArray}, converted from a
   * {@link JsonArray} using the {@link JsonMapper}. Each element of the nested {@code JsonArray} must be a
   * {@link JsonObject}.
   *
   * @param index  the index of the list to return
   * @param mapper the {@code JsonMapper} used to convert each element
   * @param <T>    the type of the list elements
   * @return the converted list at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY} or an element is not of type {@link JsonElementType#JSON_OBJECT}
   */
  public <T> List<T> getList(int index, JsonMapper<T> mapper) {
    return mapper.toList(getArray(index));
  }

  /**
   * Returns the {@link List} of type T at the specified position in this {@link JsonArray}, converted from a
   * {@link JsonArray} using the {@link JsonMapper}. Each element of the nested {@code JsonArray} must be a
   * {@link JsonObject}. If the {@link JsonElement} at index is {@link JsonElementType#NULL} then {@code null} is
   * returned.
   *
   * @param index  the index of the list to return
   * @param mapper the {@code JsonMapper} used to convert each element
   * @param <T>    the type of the list elements
   * @return the converted list at specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY} or an element is not of type {@link JsonElementType#JSON_OBJECT}
   */
  @Nullable
  public <T> List<T> getListOrNull(int index, JsonMapper<T> mapper) {
    var value = getArrayOrNull(index);

    return value == null ? null : mapper.toList(value);
  }

  /**
   * Returns the {@link List} of type T at the specified position in this {@link JsonArray}, converted from a nested
   * {@link JsonArray} by applying the converter to each element. This works for arrays of any element type, for example
   * {@code getList(0, JsonElement::asString)}.
   *
   * @param index     the index of the list to return
   * @param converter the function used to convert each {@link JsonElement}
   * @param <T>       the type of the list elements
   * @return the converted list at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY} or the converter rejects an element
   */
  public <T> List<T> getList(int index, Function<JsonElement, T> converter) {
    return getArray(index).toList(converter);
  }

  /**
   * Returns the {@link List} of type T at the specified position in this {@link JsonArray}, converted from a nested
   * {@link JsonArray} by applying the converter to each element. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index     the index of the list to return
   * @param converter the function used to convert each {@link JsonElement}
   * @param <T>       the type of the list elements
   * @return the converted list at specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#JSON_ARRAY} or the converter rejects an element
   */
  @Nullable
  public <T> List<T> getListOrNull(int index, Function<JsonElement, T> converter) {
    var value = getArrayOrNull(index);

    return value == null ? null : value.toList(converter);
  }

  <T> List<T> toList(Function<JsonElement, T> converter) {
    List<T> list = new ArrayList<>(size());

    for (JsonElement jsonElement : this) {
      list.add(converter.apply(jsonElement));
    }

    return list;
  }

  /**
   * Returns the String at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the String to return
   * @return the String at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#STRING}
   */
  public String getString(int index) {
    return get(index).asString();
  }

  /**
   * Returns the String at the specified position in this {@link JsonArray}. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the String to return
   * @return the String at specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#STRING}
   */
  @Nullable
  public String getStringOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asString();
  }

  /**
   * Returns the integer at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the integer to return
   * @return the integer at the specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   * @throws ArithmeticException if the value does not fit in an int
   */
  public int getInt(int index) {
    return get(index).asInt();
  }

  /**
   * Returns the integer at the specified position in this {@link JsonArray}. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the integer to return
   * @return the integer at specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   * @throws ArithmeticException if the value does not fit in an int
   */
  @Nullable
  public Integer getIntOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asInt();
  }

  /**
   * Returns the long at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the long to return
   * @return the long at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   */
  public long getLong(int index) {
    return get(index).asLong();
  }

  /**
   * Returns the long at the specified position in this {@link JsonArray}. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the long to return
   * @return the long at specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#LONG}
   */
  @Nullable
  public Long getLongOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asLong();
  }

  /**
   * Returns the double at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the double to return
   * @return the double at specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  public double getDouble(int index) {
    return get(index).asDouble();
  }

  /**
   * Returns the double at the specified position in this {@link JsonArray}. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the double to return
   * @return the double at specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  @Nullable
  public Double getDoubleOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asDouble();
  }

  /**
   * Returns the float at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the float to return
   * @return the float at a specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  public float getFloat(int index) {
    return get(index).asFloat();
  }

  /**
   * Returns the float at the specified position in this {@link JsonArray}. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the float to return
   * @return the float at a specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#DOUBLE} or {@link JsonElementType#LONG}
   */
  @Nullable
  public Float getFloatOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asFloat();
  }

  /**
   * Returns the boolean at the specified position in this {@link JsonArray}.
   *
   * @param index the index of the boolean to return
   * @return the boolean at a specified index
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#BOOLEAN}
   */
  public boolean getBoolean(int index) {
    return get(index).asBoolean();
  }

  /**
   * Returns the boolean at the specified position in this {@link JsonArray}. If the {@link JsonElement} at index is
   * {@link JsonElementType#NULL} then {@code null} is returned.
   *
   * @param index the index of the boolean to return
   * @return the boolean at a specified index or {@code null} if {@link JsonElementType#NULL}
   * @throws JsonElementTypeException if {@link JsonElement} at index is not of type {@link JsonElementType#BOOLEAN}
   */
  @Nullable
  public Boolean getBooleanOrNull(int index) {
    var item = get(index);

    if (item.isNull()) {
      return null;
    }

    return item.asBoolean();
  }

  /**
   * Returns true if the {@link JsonElement} at the specified position in this {@link JsonArray} as of type {@link JsonElementType#NULL}.
   *
   * @param index the index to check if {@link JsonElementType#NULL}
   * @return the true if {@link JsonElementType#NULL} is at specified index
   */
  public boolean isNull(int index) {
    return get(index).isNull();
  }

  /**
   * Appends the specified {@link JsonElement} to the end of this {@link JsonArray}. A {@code null} element is stored as
   * {@link JsonElement#NULL}.
   *
   * @param jsonElement the {@link JsonElement} to append
   * @return this
   */
  public JsonArray add(@Nullable JsonElement jsonElement) {
    elements.add(nullToJsonNull(jsonElement));

    return this;
  }

  /**
   * Inserts the specified {@link JsonElement} at the specified position in this {@link JsonArray}. A {@code null} element
   * is stored as {@link JsonElement#NULL}.
   *
   * @param index   the index to insert the {@link JsonElement} at
   * @param element the {@link JsonElement} to insert
   * @return this
   * @throws IndexOutOfBoundsException if the index is out of range
   */
  public JsonArray add(int index, @Nullable JsonElement element) {
    elements.add(index, nullToJsonNull(element));

    return this;
  }

  /**
   * Appends all the specified elements, which can be another {@link JsonArray}, to the end of this {@link JsonArray}. Any
   * {@code null} elements are stored as {@link JsonElement#NULL}.
   *
   * @param jsonElements the elements to append
   * @return this
   */
  public JsonArray addAll(Iterable<? extends @Nullable JsonElement> jsonElements) {
    // collected first so that this array, or a view of it, can be appended to itself
    List<JsonElement> newElements = new ArrayList<>();

    for (JsonElement jsonElement : jsonElements) {
      newElements.add(nullToJsonNull(jsonElement));
    }

    elements.addAll(newElements);

    return this;
  }

  /**
   * Appends the specified {@link JsonObject} to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the {@link JsonObject} to append
   * @return this
   */
  public JsonArray add(@Nullable JsonObject value) {
    add(value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified {@link JsonArray} to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the {@link JsonArray} to append
   * @return this
   */
  public JsonArray add(@Nullable JsonArray value) {
    add(value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified string to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the string to append
   * @return this
   */
  public JsonArray add(@Nullable String value) {
    add(value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified integer to the end of this {@link JsonArray}.
   *
   * @param value the integer to append
   * @return this
   */
  public JsonArray add(int value) {
    add(new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified integer to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the integer to append
   * @return this
   */
  public JsonArray add(@Nullable Integer value) {
    add(value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified long to the end of this {@link JsonArray}.
   *
   * @param value the long to append
   * @return this
   */
  public JsonArray add(long value) {
    add(new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified long to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the long to append
   * @return this
   */
  public JsonArray add(@Nullable Long value) {
    add(value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified float to the end of this {@link JsonArray}.
   *
   * @param value the float to append
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonArray add(float value) {
    add(new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified float to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the float to append
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonArray add(@Nullable Float value) {
    add(value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified double to the end of this {@link JsonArray}.
   *
   * @param value the double to append
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonArray add(double value) {
    add(new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified double to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the double to append
   * @return this
   * @throws JsonNonFiniteNumberException if value is {@code NaN} or infinite
   */
  public JsonArray add(@Nullable Double value) {
    add(value == null ? JsonElement.NULL : new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified boolean to the end of this {@link JsonArray}.
   *
   * @param value the boolean to append
   * @return this
   */
  public JsonArray add(boolean value) {
    add(new JsonElement(value));

    return this;
  }

  /**
   * Appends the specified boolean to the end of this {@link JsonArray}. If the specified value is {@code null}
   * the {@link JsonElementType#NULL} will be appended.
   *
   * @param value the boolean to append
   * @return this
   */
  public JsonArray add(@Nullable Boolean value) {
    add(value == null ? JsonElement.NULL : (value ? JsonElement.TRUE : JsonElement.FALSE));

    return this;
  }

  /**
   * Appends {@link JsonElementType#NULL} to the end of this {@link JsonArray}.
   *
   * @return this
   */
  public JsonArray addNull() {
    add(JsonElement.NULL);

    return this;
  }

  /**
   * Appends an object of type T, converted to a {@link JsonObject} using the {@link JsonMapper}, to the end of this
   * {@link JsonArray}. If the specified value is {@code null} the {@link JsonElementType#NULL} will be appended.
   *
   * @param value  the object to convert and append
   * @param mapper the {@code JsonMapper} used to convert the object
   * @param <T>    the type of the object
   * @return this
   */
  public <T> JsonArray add(@Nullable T value, JsonMapper<T> mapper) {
    return add(value == null ? null : mapper.toJson(value));
  }

  @Override
  public boolean equals(@Nullable Object other) {
    return this == other || other instanceof JsonArray otherJsonArray && elements.equals(otherJsonArray.elements);
  }

  @Override
  public int hashCode() {
    return elements.hashCode();
  }

  /**
   * Formats this {@link JsonArray} as a string with no indentation.
   *
   * @return formatted JSON string
   */
  @Override
  public String toString() {
    return toString(0);
  }

  /**
   * Formats this {@link JsonArray} as a string with specified number of spaces for indentation.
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

  private static JsonElement nullToJsonNull(@Nullable JsonElement jsonElement) {
    return jsonElement == null ? JsonElement.NULL : jsonElement;
  }
}
