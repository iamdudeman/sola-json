package technology.sola.json.tokenizer.exception;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.exception.JsonParseException;

/**
 * Exception thrown when an invalid Unicode character is found during tokenization.
 */
@NullMarked
public class InvalidUnicodeCharacterException extends JsonParseException {
  /**
   * Creates a new instance of this exception.
   *
   * @param line   the line where the invalid character was found
   * @param column the column where the invalid character was found
   */
  public InvalidUnicodeCharacterException(int line, int column) {
    super("Invalid unicode character must be 4 numbers in length at [" + line + ":" + column + "]", line, column);
  }
}
