package technology.sola.json.serializer;

/**
 * Holds configuration properties for {@link JsonSerializer}. The default used by
 * {@link technology.sola.json.SolaJson#SolaJson()} is {@code new JsonSerializerConfig(0)}, which produces compact output.
 *
 * @param spaces the spaces used for indentation. If 0, then no new lines will be added.
 */
public record JsonSerializerConfig(
  int spaces
) {
}
