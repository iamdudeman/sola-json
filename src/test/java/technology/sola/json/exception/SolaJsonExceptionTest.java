package technology.sola.json.exception;

import org.junit.jupiter.api.Test;
import technology.sola.json.JsonElement;
import technology.sola.json.SolaJson;
import technology.sola.json.parser.exception.InvalidSyntaxException;
import technology.sola.json.tokenizer.exception.InvalidCharacterException;
import technology.sola.json.tokenizer.exception.StringNotClosedException;

import static org.junit.jupiter.api.Assertions.*;

class SolaJsonExceptionTest {
  private final SolaJson solaJson = new SolaJson();

  @Test
  void whenTokenizerError_shouldBeCatchableAsJsonParseExceptionWithLineAndColumn() {
    JsonParseException exception = assertThrows(JsonParseException.class, () -> solaJson.parse("{\n  \"a\": @\n}"));

    assertInstanceOf(InvalidCharacterException.class, exception);
    assertInstanceOf(SolaJsonException.class, exception);
    assertEquals(2, exception.getLine());
    assertEquals(8, exception.getColumn());
  }

  @Test
  void whenUnclosedString_shouldReportWhereStringStarted() {
    JsonParseException exception = assertThrows(JsonParseException.class, () -> solaJson.parse("{\"a\": \"abc"));

    assertInstanceOf(StringNotClosedException.class, exception);
    assertEquals(1, exception.getLine());
    assertEquals(7, exception.getColumn());
  }

  @Test
  void whenParserError_shouldBeCatchableAsJsonParseExceptionWithLineAndColumn() {
    JsonParseException exception = assertThrows(JsonParseException.class, () -> solaJson.parse("{\"a\" 1}"));

    assertInstanceOf(InvalidSyntaxException.class, exception);
    assertEquals(1, exception.getLine());
    assertEquals(6, exception.getColumn());
  }

  @Test
  void whenWrongElementType_shouldBeCatchableAsSolaJsonException() {
    SolaJsonException exception = assertThrows(SolaJsonException.class, () -> new JsonElement("a").asInt());

    assertInstanceOf(JsonElementTypeException.class, exception);
    assertFalse(exception instanceof JsonParseException);
  }
}
