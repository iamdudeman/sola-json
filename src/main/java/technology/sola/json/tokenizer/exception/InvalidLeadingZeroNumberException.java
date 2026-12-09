package technology.sola.json.tokenizer.exception;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.exception.JsonParseException;

/**
 * Exception thrown when an invalid number starts with a leading zero is found during tokenization.
 */
@NullMarked
public class InvalidLeadingZeroNumberException extends JsonParseException {
  /**
   * Creates a new instance of this exception.
   *
   * @param line   the line where the invalid character was found
   * @param column the column where the invalid character was found
   */
  public InvalidLeadingZeroNumberException(int line, int column) {
    super("Number starting at [" + line + ":" + column + "] must not have leading zeros", line, column);
  }
}
