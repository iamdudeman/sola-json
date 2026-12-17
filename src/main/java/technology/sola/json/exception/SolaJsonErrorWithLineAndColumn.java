package technology.sola.json.exception;

/**
 * SolaJsonErrorWithLineAndColumn contains general information about an error that happened during JSON operations.
 */
public interface SolaJsonErrorWithLineAndColumn {
  /**
   * Returns the line where the syntax error began.
   *
   * @return the line where the syntax error began
   */
  int getLine();

  /**
   * Returns the column where the syntax error began.
   *
   * @return the column where the syntax error began
   */
  int getColumn();
}
