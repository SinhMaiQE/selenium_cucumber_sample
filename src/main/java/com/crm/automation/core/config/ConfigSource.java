package com.crm.automation.core.config;

import com.crm.automation.core.exceptions.FrameworkException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Layered key/value configuration. Resolution order (first match wins):
 * <ol>
 *     <li>JVM system property — {@code -Dbrowser=firefox}</li>
 *     <li>OS environment variable — {@code BROWSER=firefox} (dots become underscores, upper-case)</li>
 *     <li>{@code config/env/<env>.properties} — environment specific values</li>
 *     <li>{@code config/default.properties} — framework defaults</li>
 * </ol>
 * The active environment is itself resolved with the same rules from the key {@code env}.
 */
public final class ConfigSource {

    private static final String DEFAULT_FILE = "config/default.properties";
    private static final String ENV_FILE_PATTERN = "config/env/%s.properties";
    private static final String DEFAULT_ENV = "dev";

    private final Properties fileProperties;
    private final String environment;

    private ConfigSource(Properties fileProperties, String environment) {
        this.fileProperties = fileProperties;
        this.environment = environment;
    }

    public static ConfigSource load() {
        Properties props = new Properties();
        loadInto(props, DEFAULT_FILE);

        String env = fromRuntime("env").orElse(props.getProperty("env", DEFAULT_ENV)).trim();
        loadInto(props, String.format(ENV_FILE_PATTERN, env));
        return new ConfigSource(props, env);
    }

    public String environment() {
        return environment;
    }

    public Optional<String> find(String key) {
        return fromRuntime(key)
                .or(() -> Optional.ofNullable(fileProperties.getProperty(key)))
                .map(String::trim)
                .filter(v -> !v.isEmpty());
    }

    public String require(String key) {
        return find(key).orElseThrow(() -> new FrameworkException(
                "Missing required config '" + key + "' for env '" + environment + "'"));
    }

    public String get(String key, String defaultValue) {
        return find(key).orElse(defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        return find(key).map(v -> {
            try {
                return Integer.parseInt(v);
            } catch (NumberFormatException e) {
                throw new FrameworkException("Config '" + key + "' is not an integer: " + v, e);
            }
        }).orElse(defaultValue);
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return find(key).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    // ─── internals ─────────────────────────────────────────────────────────

    private static Optional<String> fromRuntime(String key) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) {
            return Optional.of(sys);
        }
        String envVar = System.getenv(key.replace('.', '_').toUpperCase(Locale.ROOT));
        return Optional.ofNullable(envVar).filter(v -> !v.isBlank());
    }

    private static void loadInto(Properties target, String resource) {
        try (InputStream in = ConfigSource.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new FrameworkException("Config file not found on classpath: " + resource);
            }
            target.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new FrameworkException("Failed to read config file: " + resource, e);
        }
    }
}
