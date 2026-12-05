package com.crm.automation.core.data;

import com.crm.automation.core.exceptions.FrameworkException;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Reads JSON test data from the classpath and maps it to typed objects (records/POJOs).
 * Files are parsed once and cached; lookups use dot-notation paths, e.g. {@code "security.payloads"}.
 */
public final class JsonDataReader {

    private static final Gson GSON = new Gson();
    private static final Map<String, JsonDataReader> CACHE = new ConcurrentHashMap<>();

    private final String resource;
    private final JsonElement root;

    private JsonDataReader(String resource, JsonElement root) {
        this.resource = resource;
        this.root = root;
    }

    public static JsonDataReader fromClasspath(String resource) {
        return CACHE.computeIfAbsent(resource, JsonDataReader::parse);
    }

    public String getString(String path) {
        return node(path).getAsString();
    }

    public <T> T get(String path, Class<T> type) {
        return GSON.fromJson(node(path), type);
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getList(String path, Class<T> itemType) {
        return (List<T>) GSON.fromJson(node(path), TypeToken.getParameterized(List.class, itemType).getType());
    }

    private JsonElement node(String path) {
        JsonElement current = root;
        for (String segment : path.split("\\.")) {
            if (current == null || !current.isJsonObject() || !current.getAsJsonObject().has(segment)) {
                throw new FrameworkException("Path '" + path + "' not found in " + resource
                        + " (failed at '" + segment + "')");
            }
            current = current.getAsJsonObject().get(segment);
        }
        return current;
    }

    private static JsonDataReader parse(String resource) {
        InputStream in = JsonDataReader.class.getClassLoader().getResourceAsStream(resource);
        if (in == null) {
            throw new FrameworkException("Test data file not found on classpath: " + resource);
        }
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return new JsonDataReader(resource, JsonParser.parseReader(reader));
        } catch (Exception e) {
            throw new FrameworkException("Failed to parse test data: " + resource, e);
        }
    }
}
