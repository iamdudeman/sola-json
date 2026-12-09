package technology.sola.json.tokenizer.exception;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.exception.JsonParseException;

/**
 * Exception thrown when an invalid decimal number is found during tokenization.
 */
@NullMarked
public class InvalidDecimalNumberException extends JsonParseException {
  /**
   * Creates a new instance of this exception.
   *
   * @param line the line where the invalid character was found
   * @param column the column where the invalid character was found
   */
  public InvalidDecimalNumberException(int line, int column) {
    super("Number following decimal expected starting at [" + line + ":" + column + "]", line, column);
  }
}
