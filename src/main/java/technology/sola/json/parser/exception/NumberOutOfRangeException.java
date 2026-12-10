package technology.sola.json.parser.exception;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.exception.JsonParseException;

/**
 * Exception thrown when a JSON number is too large in magnitude to be represented as a finite {@code double}.
 */
@NullMarked
public class NumberOutOfRangeException extends JsonParseException {
  private transient final String value;

  /**
   * Creates a new instance of this exception.
   *
   * @param value  the number as it appeared in the JSON string
   * @param line   the line where the number starts
   * @param column the column where the number starts
   */
  public NumberOutOfRangeException(String value, int line, int column) {
    super(String.format("Number [%s] is out of range for a double at [%s:%s]", value, line, column), line, column);
    this.value = value;
  }

  /**
   * @return the number as it appeared in the JSON string
   */
  public String getValue() {
    return value;
  }
}
