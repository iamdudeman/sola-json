package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

import java.util.List;

/**
 * Exception thrown when invalid syntax is discovered during parsing. Tokens are reported by name, such as
 * {@code L_CURLY}, {@code STRING} or {@code EOF}.
 */
@NullMarked
public class InvalidSyntaxException extends JsonParseException {
  private transient final String actual;
  private transient final List<String> expected;

  /**
   * Creates a new instance of this exception.
   *
   * @param actual   the name of the token that was received
   * @param expected the names of the tokens that were expected
   * @param line     the line where the received token starts
   * @param column   the column where the received token starts
   */
  public InvalidSyntaxException(String actual, List<String> expected, int line, int column) {
    super(
      String.format("Expected [%s] but received [%s] at [%s:%s]", String.join(" or ", expected), actual, line, column),
      line,
      column
    );

    this.actual = actual;
    this.expected = List.copyOf(expected);
  }

  /**
   * Returns the name of the token that was received.
   *
   * @return the name of the token that was received
   */
  public String getActual() {
    return actual;
  }

  /**
   * Returns the names of the tokens that were expected, as an unmodifiable list.
   *
   * @return the names of the tokens that were expected, as an unmodifiable list
   */
  public List<String> getExpected() {
    return expected;
  }
}
