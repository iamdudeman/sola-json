package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

/**
 * Exception thrown when a required key is not present in a {@link technology.sola.json.JsonObject}.
 */
@NullMarked
public class JsonMissingKeyException extends SolaJsonException {
  private transient final String key;

  /**
   * Creates a new instance of this exception.
   *
   * @param key the key that was not found
   */
  public JsonMissingKeyException(String key) {
    super(String.format("JsonObject does not contain key [%s]", key));
    this.key = key;
  }

  /**
   * Returns the key that was not found.
   *
   * @return the key that was not found
   */
  public String getKey() {
    return key;
  }
}
