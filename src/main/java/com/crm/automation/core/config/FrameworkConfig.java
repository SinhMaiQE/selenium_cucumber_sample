package com.crm.automation.core.config;

import com.crm.automation.core.driver.BrowserType;
import com.crm.automation.core.driver.ExecutionMode;

import java.time.Duration;

/**
 * Typed, immutable view of the framework configuration.
 * All code reads settings through this class instead of raw string keys,
 * so a typo becomes a compile error and every setting has one documented default.
 */
public final class FrameworkConfig {

    private static final FrameworkConfig INSTANCE = new FrameworkConfig(ConfigSource.load());

    private final ConfigSource source;

    private FrameworkConfig(ConfigSource source) {
        this.source = source;
    }

    public static FrameworkConfig get() {
        return INSTANCE;
    }

    /** Escape hatch for application-specific keys (e.g. user credentials). */
    public ConfigSource source() {
        return source;
    }

    // ─── Environment ───────────────────────────────────────────────────────

    public String environment() {
        return source.environment();
    }

    public String baseUrl() {
        String url = source.require("base.url");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    // ─── Browser / execution ───────────────────────────────────────────────

    public BrowserType browser() {
        return BrowserType.from(source.get("browser", "chrome"));
    }

    public boolean headless() {
        return source.getBoolean("headless", false);
    }

    public ExecutionMode executionMode() {
        return ExecutionMode.from(source.get("execution", "local"));
    }

    public String gridUrl() {
        return source.require("grid.url");
    }

    public int windowWidth() {
        return source.getInt("window.width", 1920);
    }

    public int windowHeight() {
        return source.getInt("window.height", 1080);
    }

    // ─── Timeouts ──────────────────────────────────────────────────────────

    public Duration explicitWait() {
        return Duration.ofSeconds(source.getInt("timeout.explicit.seconds", 15));
    }

    /** Short wait used for negative / "should not appear" checks. */
    public Duration shortWait() {
        return Duration.ofSeconds(source.getInt("timeout.short.seconds", 3));
    }

    public Duration pageLoadTimeout() {
        return Duration.ofSeconds(source.getInt("timeout.pageload.seconds", 60));
    }

    // ─── Reporting & stability ─────────────────────────────────────────────

    public boolean screenshotOnFail() {
        return source.getBoolean("screenshot.on.fail", true);
    }

    public boolean pageSourceOnFail() {
        return source.getBoolean("pagesource.on.fail", false);
    }

    public boolean videoOnFail() {
        return source.getBoolean("video.on.fail", false);
    }

    public int retryCount() {
        return source.getInt("retry.count", 1);
    }
}
