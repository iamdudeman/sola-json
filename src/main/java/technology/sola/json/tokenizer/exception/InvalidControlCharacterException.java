package technology.sola.json.tokenizer.exception;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.exception.JsonParseException;

/**
 * Exception thrown when an invalid control character is found during tokenization.
 */
@NullMarked
public class InvalidControlCharacterException extends JsonParseException {
  /**
   * Creates a new instance of this exception.
   *
   * @param line   the line where the invalid character was found
   * @param column the column where the invalid character was found
   */
  public InvalidControlCharacterException(int line, int column) {
    super("Invalid control character at [" + line + ":" + column + "]", line, column);
  }
}
