package technology.sola.json.tokenizer.exception;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.exception.JsonParseException;

/**
 * Exception thrown when an invalid negative number is found during tokenization.
 */
@NullMarked
public class InvalidNegativeNumberException extends JsonParseException {
  /**
   * Creates a new instance of this exception.
   *
   * @param line the line where the invalid character was found
   * @param column the column where the invalid character was found
   */
  public InvalidNegativeNumberException(int line, int column) {
    super("Negative number expected following '-' at [" + line + ":" + column + "]", line, column);
  }
}
