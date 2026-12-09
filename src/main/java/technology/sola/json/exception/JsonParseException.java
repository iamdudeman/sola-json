package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

/**
 * Base class for exceptions thrown while tokenizing or parsing a JSON string. Each one carries the line and column
 * where the error was found.
 */
@NullMarked
public class JsonParseException extends SolaJsonException implements SolaJsonErrorWithLineAndColumn {
  private transient final int line;
  private transient final int column;

  /**
   * Creates a new instance of this exception.
   *
   * @param message the detail message
   * @param line    the line where the error was found
   * @param column  the column where the error was found
   */
  public JsonParseException(String message, int line, int column) {
    super(message);
    this.line = line;
    this.column = column;
  }

  @Override
  public int getLine() {
    return line;
  }

  @Override
  public int getColumn() {
    return column;
  }
}
