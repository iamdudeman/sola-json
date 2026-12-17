package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

/**
 * Exception for when an invalid keyword is found during tokenization.
 */
@NullMarked
public class InvalidKeywordException extends JsonParseException {
  private transient final String expected;
  private transient final String actual;

  /**
   * Creates a new instance of this exception.
   *
   * @param keyword     the expected keyword
   * @param current     the keyword currently read
   * @param invalidChar the invalid character for the expected keyword
   * @param line        line where the invalid character was found
   * @param column      column where the invalid character was found
   */
  public InvalidKeywordException(String keyword, String current, char invalidChar, int line, int column) {
    super("Expected keyword [" + keyword + "] but received [" + current + invalidChar + "] at [" + line + ":" + column + "]", line, column);
    this.expected = keyword;
    this.actual = current + invalidChar;
  }

  /**
   * Returns the expected keyword.
   *
   * @return the expected keyword
   */
  public String getExpected() {
    return expected;
  }

  /**
   * Returns the received keyword.
   *
   * @return the received keyword
   */
  public String getActual() {
    return actual;
  }
}
