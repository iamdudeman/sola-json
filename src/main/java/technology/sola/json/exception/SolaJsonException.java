package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

/**
 * Base class for all exceptions thrown by sola-json. Catch this to handle any JSON error, whether from parsing,
 * tokenizing or accessing a {@link technology.sola.json.JsonElement} as the wrong type.
 */
@NullMarked
public class SolaJsonException extends RuntimeException {
  /**
   * Creates a new instance of this exception.
   *
   * @param message the detail message
   */
  public SolaJsonException(String message) {
    super(message);
  }
}
