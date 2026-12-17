/**
 * Defines the sola-json API, a lightweight JSON parsing and serialization library with no runtime dependencies other
 * than JSpecify nullness annotations. Start with {@link technology.sola.json.SolaJson}.
 */
module technology.sola.json {
  requires org.jspecify;

  exports technology.sola.json;
  exports technology.sola.json.exception;
  exports technology.sola.json.mapper;
  exports technology.sola.json.serializer;
}
