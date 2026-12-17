/**
 * This package provides the core classes for sola-json.
 * <p>
 * {@link technology.sola.json.SolaJson} is the entry point for parsing JSON strings and serializing them back. Parsed
 * JSON is represented as a tree of {@link technology.sola.json.JsonElement}s, where objects are
 * {@link technology.sola.json.JsonObject}s and arrays are {@link technology.sola.json.JsonArray}s.
 * <pre>{@code
 * SolaJson solaJson = new SolaJson();
 * JsonObject root = solaJson.parse("{\"users\":[{\"name\":\"Ada\"}]}").asObject();
 *
 * root.getArray("users").getObject(0).getString("name"); // "Ada"
 * root.at("/users/0/name").asString();                   // "Ada", using a JSON Pointer
 *
 * root.put("count", 1);
 * solaJson.stringify(root); // {"users":[{"name":"Ada"}],"count":1}
 * }</pre>
 * <p>
 * To convert between JSON and your own Java types, implement a {@link technology.sola.json.mapper.JsonMapper}. Every
 * exception thrown by sola-json extends {@link technology.sola.json.exception.SolaJsonException}.
 */
package technology.sola.json;
