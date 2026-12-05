package com.crm.automation.core.driver;

import com.crm.automation.core.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

import java.util.Optional;

/**
 * Owns one WebDriver per thread, enabling parallel execution.
 * <p>
 * Drivers are started explicitly by the test lifecycle; {@link #getDriver()} never creates
 * a browser implicitly, so a late call (e.g. from a reporting listener) can't spawn a stray browser.
 */
public final class DriverManager {

    private static final Logger LOG = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start() {
        if (DRIVER.get() == null) {
            DRIVER.set(DriverFactory.create(FrameworkConfig.get()));
        }
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "No WebDriver started for thread '" + Thread.currentThread().getName()
                            + "'. Call DriverManager.start() (done by the test lifecycle) first.");
        }
        return driver;
    }

    /** The current thread's driver, if one is running. Safe to call from listeners. */
    public static Optional<WebDriver> current() {
        return Optional.ofNullable(DRIVER.get());
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
            LOG.info("Browser closed");
        } catch (RuntimeException e) {
            LOG.warn("Error while quitting browser: {}", e.getMessage());
        } finally {
            DRIVER.remove();
        }
    }
}
