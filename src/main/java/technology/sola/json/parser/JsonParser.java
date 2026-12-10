package technology.sola.json.parser;

import org.jspecify.annotations.NullMarked;
import technology.sola.json.JsonArray;
import technology.sola.json.JsonElement;
import technology.sola.json.JsonObject;
import technology.sola.json.parser.exception.InvalidSyntaxException;
import technology.sola.json.parser.exception.NumberOutOfRangeException;
import technology.sola.json.tokenizer.Token;
import technology.sola.json.tokenizer.TokenType;
import technology.sola.json.tokenizer.JsonTokenizer;

import java.util.ArrayList;
import java.util.List;

/**
 * A JSON parser implementation.
 */
@NullMarked
public class JsonParser {
  private final JsonTokenizer jsonTokenizer;
  private Token currentToken;

  /**
   * Creates a new instance using the provided {@link JsonTokenizer}.
   *
   * @param jsonTokenizer the tokenizer to use for parsing
   */
  public JsonParser(JsonTokenizer jsonTokenizer) {
    this.jsonTokenizer = jsonTokenizer;
    currentToken = jsonTokenizer.getNextToken();
  }

  /**
   * Parses using the provided {@link JsonTokenizer}.
   *
   * @return the root {@link JsonElement}
   */
  public JsonElement parse() {
    JsonElement node = ruleRoot();

    if (currentToken.type() != TokenType.EOF) {
      throw new InvalidSyntaxException(currentToken, TokenType.EOF);
    }

    return node;
  }

  private JsonElement ruleRoot() {
    return switch (currentToken.type()) {
      case L_BRACKET -> new JsonElement(ruleArray());
      case L_CURLY -> new JsonElement(ruleObject());
      default ->
        throw new InvalidSyntaxException(currentToken, TokenType.L_BRACKET, TokenType.L_CURLY);
    };
  }

  private JsonObject ruleObject() {
    eat(TokenType.L_CURLY);
    JsonObject jsonObject = new JsonObject();

    if (currentToken.type() != TokenType.R_CURLY) {
      var pair = rulePair();

      jsonObject.put(pair.key.value(), pair.value);
    }

    while (currentToken.type() == TokenType.COMMA) {
      eat(TokenType.COMMA);

      var pair = rulePair();

      jsonObject.put(pair.key.value(), pair.value);
    }

    eat(TokenType.R_CURLY);
    return jsonObject;
  }

  private JsonArray ruleArray() {
    eat(TokenType.L_BRACKET);
    List<JsonElement> children = new ArrayList<>();

    if (currentToken.type() != TokenType.R_BRACKET) {
      children.add(ruleValue());
    }

    while (currentToken.type() == TokenType.COMMA) {
      eat(TokenType.COMMA);
      children.add(ruleValue());
    }

    eat(TokenType.R_BRACKET);
    return new JsonArray(children);
  }

  private JsonObjectPair rulePair() {
    Token nameToken = eat(TokenType.STRING);
    eat(TokenType.COLON);

    return new JsonObjectPair(nameToken, ruleValue());
  }

  private record JsonObjectPair(Token key, JsonElement value) {
  }

  private JsonElement ruleValue() {
    return switch (currentToken.type()) {
      case L_BRACKET -> new JsonElement(ruleArray());
      case L_CURLY -> new JsonElement(ruleObject());
      case TRUE -> {
        eat(TokenType.TRUE);
        yield JsonElement.TRUE;
      }
      case FALSE -> {
        eat(TokenType.FALSE);
        yield JsonElement.FALSE;
      }
      case NULL -> {
        eat(TokenType.NULL);
        yield JsonElement.NULL;
      }
      case STRING -> new JsonElement(eat(TokenType.STRING).value());
      case NUMBER -> {
        Token token = eat(TokenType.NUMBER);
        String value = token.value();

        yield isDecimalNumber(value)
          ? new JsonElement(parseFiniteDouble(token, value))
          : new JsonElement(Long.parseLong(value));
      }
      default -> throw new InvalidSyntaxException(
        currentToken,
        TokenType.L_BRACKET, TokenType.L_CURLY, TokenType.TRUE, TokenType.FALSE, TokenType.NULL, TokenType.STRING, TokenType.NUMBER
      );
    };
  }

  private static double parseFiniteDouble(Token token, String value) {
    double parsed = Double.parseDouble(value);

    // the tokenizer only produces valid JSON numbers, so the only non-finite result is overflow to infinity
    if (Double.isInfinite(parsed)) {
      throw new NumberOutOfRangeException(value, token.line(), token.column());
    }

    return parsed;
  }

  private static boolean isDecimalNumber(String value) {
    for (int i = 0; i < value.length(); i++) {
      char c = value.charAt(i);

      if (c == '.' || c == 'e' || c == 'E') {
        return true;
      }
    }

    return false;
  }

  private Token eat(TokenType tokenType) {
    var token = currentToken;

    if (currentToken.type() == tokenType) {
      currentToken = jsonTokenizer.getNextToken();

      return token;
    } else {
      throw new InvalidSyntaxException(currentToken, tokenType);
    }
  }
}
