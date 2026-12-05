package com.crm.automation.core.reporting;

import com.crm.automation.core.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

/** Writes {@code environment.properties} shown on the Allure report overview (once per JVM). */
public final class AllureEnvironmentWriter {

    private static final Logger LOG = LogManager.getLogger(AllureEnvironmentWriter.class);
    private static final AtomicBoolean WRITTEN = new AtomicBoolean(false);

    private AllureEnvironmentWriter() {
    }

    public static void write() {
        if (!WRITTEN.compareAndSet(false, true)) {
            return;
        }
        FrameworkConfig cfg = FrameworkConfig.get();
        Properties props = new Properties();
        props.setProperty("Environment", cfg.environment());
        props.setProperty("Base URL", cfg.baseUrl());
        props.setProperty("Browser", cfg.browser().name());
        props.setProperty("Headless", String.valueOf(cfg.headless()));
        props.setProperty("Execution", cfg.executionMode().name());
        props.setProperty("OS", System.getProperty("os.name"));
        props.setProperty("Java", System.getProperty("java.version"));

        Path dir = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        try {
            Files.createDirectories(dir);
            try (OutputStream out = Files.newOutputStream(dir.resolve("environment.properties"))) {
                props.store(out, "Allure environment");
            }
        } catch (IOException e) {
            LOG.warn("Could not write Allure environment.properties: {}", e.getMessage());
        }
    }
}
