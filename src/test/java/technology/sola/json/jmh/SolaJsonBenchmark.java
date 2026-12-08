package technology.sola.json.jmh;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonParser;
import org.openjdk.jmh.annotations.*;
import technology.sola.json.JsonElement;
import technology.sola.json.SolaJson;
import technology.sola.json.tokenizer.JsonTokenizer;
import technology.sola.json.tokenizer.TokenType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * Compares sola-json parsing against Gson and Jackson tree parsing.
 * <p>
 * Each benchmark runs once per input file (see {@link #file}), so results can be compared per file size and shape.
 * Parser instances that are designed to be reused (SolaJson, Jackson's ObjectMapper) are created once in setup so that
 * only parsing is measured.
 * <p>
 * Run all: {@code ./gradlew jmhBenchmark}
 * <br>
 * Run a subset, e.g.: {@code ./gradlew jmhBenchmark --args="solaJson -p file=big-file"}
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(value = 2, jvmArgsAppend = {"-Xms2g", "-Xmx2g"})
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class SolaJsonBenchmark {
  @Param({"users", "comments", "photos", "big-file"})
  private String file;

  private String json;
  private SolaJson solaJson;
  private ObjectMapper objectMapper;

  @Setup(Level.Trial)
  public void setup() throws IOException {
    json = readResource("/performance/" + file + ".json");
    solaJson = new SolaJson();
    objectMapper = new ObjectMapper();
  }

  @Benchmark
  public JsonElement solaJson() {
    return solaJson.parse(json);
  }

  @Benchmark
  public int solaJsonTokenizeOnly() {
    // returns the token count (rather than consuming every token) so tokens are treated the same as in the parser
    JsonTokenizer tokenizer = new JsonTokenizer(json);
    int tokenCount = 0;

    while (tokenizer.getNextToken().type() != TokenType.EOF) {
      tokenCount++;
    }

    return tokenCount;
  }

  @Benchmark
  public com.google.gson.JsonElement gson() {
    return JsonParser.parseString(json);
  }

  @Benchmark
  public com.fasterxml.jackson.databind.JsonNode jackson() throws JsonProcessingException {
    return objectMapper.readTree(json);
  }

  private static String readResource(String resourcePath) throws IOException {
    try (InputStream inputStream = SolaJsonBenchmark.class.getResourceAsStream(resourcePath)) {
      if (inputStream == null) {
        throw new IOException("Benchmark resource not found: " + resourcePath);
      }

      return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    }
  }
}
