package technology.sola.json.tokenizer;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.exception.*;

/**
 * A JSON tokenizer implementation.
 */
@NullMarked
public class JsonTokenizer {
  private final char[] characters;
  private boolean isDone = false;
  private char currentChar;
  private int textIndex;
  private int column = 1;
  private int line = 1;

  /**
   * Creates a {@link JsonTokenizer} for the specified string.
   *
   * @param text the string to tokenize
   */
  public JsonTokenizer(String text) {
    characters = text.toCharArray();

    if (characters.length == 0) {
      isDone = true;
    } else {
      currentChar = characters[textIndex];
    }
  }

  /**
   * @return finds and returns the next valid token in the string
   */
  public Token getNextToken() {
    skipWhitespace();

    int line = this.line;
    int column = this.column;

    if (isDone) {
      return new Token(TokenType.EOF, line, column);
    }

    char unboxedCurrentChar = currentChar;

    if (unboxedCurrentChar == ':') {
      advance();
      return new Token(TokenType.COLON, line, column);
    }

    if (unboxedCurrentChar == ',') {
      advance();
      return new Token(TokenType.COMMA, line, column);
    }

    if (unboxedCurrentChar == '[') {
      advance();
      return new Token(TokenType.L_BRACKET, line, column);
    }

    if (unboxedCurrentChar == ']') {
      advance();
      return new Token(TokenType.R_BRACKET, line, column);
    }

    if (unboxedCurrentChar == '{') {
      advance();
      return new Token(TokenType.L_CURLY, line, column);
    }

    if (unboxedCurrentChar == '}') {
      advance();
      return new Token(TokenType.R_CURLY, line, column);
    }

    if (unboxedCurrentChar == '"') {
      return tokenString();
    }

    if (unboxedCurrentChar == '-' || isDigit(unboxedCurrentChar)) {
      return tokenNumber();
    }

    if (unboxedCurrentChar == 't') {
      return tokenTrue();
    }

    if (unboxedCurrentChar == 'f') {
      return tokenFalse();
    }

    if (unboxedCurrentChar == 'n') {
      return tokenNull();
    }

    throw new InvalidCharacterException(unboxedCurrentChar, line, column);
  }

  private void skipWhitespace() {
    while (!isDone) {
      char c = currentChar;

      if (c == '\n') {
        line++;
        // advance() increments column, so the first character of the new line ends up at column 1
        column = 0;
        advance();
      } else if (Character.isWhitespace(c)) {
        advance();
      } else {
        return;
      }
    }
  }

  private Token tokenTrue() {
    int line = this.line;
    int column = this.column;

    advance();
    if (currentChar != 'r') throw new InvalidKeywordException("true", "t", currentChar, line, column);
    advance();
    if (currentChar != 'u') throw new InvalidKeywordException("true", "tr", currentChar, line, column);
    advance();
    if (currentChar != 'e') throw new InvalidKeywordException("true", "tru", currentChar, line, column);
    advance();

    return new Token(TokenType.TRUE, line, column);
  }

  private Token tokenNull() {
    int line = this.line;
    int column = this.column;
    advance();
    if (currentChar != 'u') throw new InvalidKeywordException("null", "n", currentChar, line, column);
    advance();
    if (currentChar != 'l') throw new InvalidKeywordException("null", "nu", currentChar, line, column);
    advance();
    if (currentChar != 'l') throw new InvalidKeywordException("null", "nul", currentChar, line, column);
    advance();

    return new Token(TokenType.NULL, line, column);
  }

  private Token tokenFalse() {
    int line = this.line;
    int column = this.column;
    advance();
    if (currentChar != 'a') throw new InvalidKeywordException("false", "f", currentChar, line, column);
    advance();
    if (currentChar != 'l') throw new InvalidKeywordException("false", "fa", currentChar, line, column);
    advance();
    if (currentChar != 's') throw new InvalidKeywordException("false", "fal", currentChar, line, column);
    advance();
    if (currentChar != 'e') throw new InvalidKeywordException("false", "fals", currentChar, line, column);
    advance();

    return new Token(TokenType.FALSE, line, column);
  }

  private Token tokenString() {
    int initialColumn = column;
    // StringBuilder required if the escaped character is present
    StringBuilder stringTokenWithEscapesBuilder = null;

    // These local fields save a lot of time from field lookups
    char[] buffer = characters;
    int localPos = textIndex + 1;
    char localChar = buffer[localPos];
    int start = localPos;

    while (localChar != '\"') {
      if (localChar == '\t' || localChar == '\n') {
        throw new InvalidUnicodeCharacterException(line, initialColumn);
      }

      if (localChar == '\\') {
        if (stringTokenWithEscapesBuilder == null) {
          stringTokenWithEscapesBuilder = new StringBuilder();
          stringTokenWithEscapesBuilder.append(buffer, start, localPos - start);
        }

        localPos = advanceEscapeCharacter(buffer, localPos, stringTokenWithEscapesBuilder);
      } else if (stringTokenWithEscapesBuilder != null) {
        stringTokenWithEscapesBuilder.append(localChar);
      }

      localPos++;
      if (localPos >= buffer.length) {
        throw new StringNotClosedException(line, initialColumn);
      }
      localChar = buffer[localPos];
    }

    String tokenValue = stringTokenWithEscapesBuilder == null
      ? new String(buffer, start, localPos - start)
      : stringTokenWithEscapesBuilder.toString();

    textIndex = localPos;
    // move column to the closing quote (+1 for the opening quote), then advance past it
    column += localPos - start + 1;
    advance();

    return new Token(TokenType.STRING, tokenValue, line, initialColumn);
  }

  private Token tokenNumber() {
    // These local fields save a lot of time from field lookups ('\0' is used past the end of the buffer)
    char[] buffer = characters;
    int length = buffer.length;
    int line = this.line;
    int startColumn = column;
    int startIndex = textIndex;
    int pos = startIndex;
    char character = buffer[pos];

    if (character == '-') {
      character = ++pos < length ? buffer[pos] : '\0';

      if (!isDigit(character)) {
        throw new InvalidNegativeNumberException(line, startColumn);
      }
    }

    // integer part
    if (character == '0') {
      character = ++pos < length ? buffer[pos] : '\0';

      if (isDigit(character)) {
        throw new InvalidLeadingZeroNumberException(line, startColumn);
      }
    } else {
      do {
        character = ++pos < length ? buffer[pos] : '\0';
      } while (isDigit(character));
    }

    // fraction
    if (character == '.') {
      int dotColumn = startColumn + pos - startIndex;
      character = ++pos < length ? buffer[pos] : '\0';

      if (!isDigit(character)) {
        throw new InvalidDecimalNumberException(line, dotColumn);
      }

      do {
        character = ++pos < length ? buffer[pos] : '\0';
      } while (isDigit(character));
    }

    // exponent
    if (character == 'e' || character == 'E') {
      int exponentColumn = startColumn + pos - startIndex;
      character = ++pos < length ? buffer[pos] : '\0';

      if (character == '+' || character == '-') {
        character = ++pos < length ? buffer[pos] : '\0';
      }

      if (!isDigit(character)) {
        throw new InvalidExponentNumberException(line, exponentColumn);
      }

      do {
        character = ++pos < length ? buffer[pos] : '\0';
      } while (isDigit(character));
    }

    int characterCount = pos - startIndex;

    // move to the last character of the number, then advance past it
    textIndex = pos - 1;
    column = startColumn + characterCount - 1;
    advance();

    return new Token(TokenType.NUMBER, new String(buffer, startIndex, characterCount), line, startColumn);
  }

  private int advanceEscapeCharacter(char[] buffer, int pos, StringBuilder stringBuilder) {
    int localPos = pos + 1;

    if (localPos >= buffer.length) {
      throw new InvalidControlCharacterException(line, column + pos - textIndex);
    }

    currentChar = buffer[localPos];

    char result = switch (currentChar) {
      case '"' -> '\"';
      case '\\' -> '\\';
      case '/' -> '/';
      case 'b' -> '\b';
      case 'f' -> '\f';
      case 'n' -> '\n';
      case 'r' -> '\r';
      case 't' -> '\t';
      case 'u' -> {
        localPos++;

        if (localPos + 4 > buffer.length) {
          throw new InvalidUnicodeCharacterException(line, column + pos - textIndex);
        }

        try {
          int codePoint = Integer.parseInt(new String(buffer, localPos, 4), 16);
          localPos += 3;
          yield (char) codePoint;
        } catch (NumberFormatException ex) {
          throw new InvalidUnicodeCharacterException(line, column + pos - textIndex);
        }
      }
      default -> throw new InvalidControlCharacterException(line, column + pos - textIndex);
    };

    stringBuilder.append(result);
    return localPos;
  }

  private void advance() {
    char[] characters = this.characters;

    textIndex++;
    column++;

    if (textIndex < characters.length) {
      currentChar = characters[textIndex];
    } else {
      currentChar = '\0';
      isDone = true;
    }
  }

  private boolean isDigit(char c) {
    // char subtraction wraps around for values below '0', so a single unsigned comparison covers both bounds
    return (char) (c - '0') <= 9;
  }
}
