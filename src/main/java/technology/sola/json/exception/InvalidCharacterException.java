package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

/**
 * Exception for when an invalid character is found during tokenization.
 */
@NullMarked
public class InvalidCharacterException extends JsonParseException {
  private transient final char invalidCharacter;

  /**
   * Creates a new instance of this exception.
   *
   * @param invalidCharacter the invalid character
   * @param line       line where the invalid character was found
   * @param column       column where the invalid character was found
   */
  public InvalidCharacterException(char invalidCharacter, int line, int column) {
    super(String.format("Invalid character [%s] at [%s:%s]", invalidCharacter, line, column), line, column);

    this.invalidCharacter = invalidCharacter;
  }

  /**
   * Returns the invalid character.
   *
   * @return the invalid character
   */
  public char getInvalidCharacter() {
    return invalidCharacter;
  }
}
