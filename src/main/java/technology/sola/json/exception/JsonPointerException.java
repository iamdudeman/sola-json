package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

/**
 * Exception thrown when a JSON Pointer has invalid syntax or does not resolve to a
 * {@link technology.sola.json.JsonElement}.
 */
@NullMarked
public class JsonPointerException extends SolaJsonException {
  private transient final String pointer;

  /**
   * Creates a new instance of this exception.
   *
   * @param pointer the JSON Pointer that failed
   * @param reason  the reason the JSON Pointer failed
   */
  public JsonPointerException(String pointer, String reason) {
    super(String.format("JSON Pointer [%s] %s", pointer, reason));
    this.pointer = pointer;
  }

  /**
   * Returns the JSON Pointer that failed.
   *
   * @return the JSON Pointer that failed
   */
  public String getPointer() {
    return pointer;
  }
}
