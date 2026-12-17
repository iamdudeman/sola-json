package technology.sola.json.exception;

import org.jspecify.annotations.NullMarked;

/**
 * Exception thrown when a {@code NaN} or infinite number is used as a {@link technology.sola.json.JsonElement}. JSON
 * has no representation for these values.
 */
@NullMarked
public class JsonNonFiniteNumberException extends SolaJsonException {
  private transient final double value;

  /**
   * Creates a new instance of this exception.
   *
   * @param value the non-finite value that was rejected
   */
  public JsonNonFiniteNumberException(double value) {
    super(String.format("JSON numbers must be finite but received [%s]", value));
    this.value = value;
  }

  /**
   * Returns the non-finite value that was rejected.
   *
   * @return the non-finite value that was rejected
   */
  public double getValue() {
    return value;
  }
}
