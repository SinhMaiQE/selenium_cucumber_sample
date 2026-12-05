package com.crm.automation.core.driver;

import com.crm.automation.core.config.FrameworkConfig;
import com.crm.automation.core.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/**
 * Builds a fully configured {@link WebDriver} (local or remote).
 * Stateless — lifecycle/thread ownership lives in {@link DriverManager}.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver create(FrameworkConfig config) {
        BrowserType browser = config.browser();
        boolean headless = config.headless();
        MutableCapabilities options = browser.options(headless);

        LOG.info("Starting {} browser [{}] (headless={})", config.executionMode(), browser, headless);
        WebDriver driver = switch (config.executionMode()) {
            case LOCAL -> browser.createLocal(options);
            case REMOTE -> new RemoteWebDriver(toUrl(config.gridUrl()), options);
        };

        // Explicit waits only: implicit waits are disabled to avoid compounded timeouts.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(config.pageLoadTimeout());

        if (headless || config.executionMode() == ExecutionMode.REMOTE) {
            driver.manage().window().setSize(new Dimension(config.windowWidth(), config.windowHeight()));
        } else {
            driver.manage().window().maximize();
        }
        return driver;
    }

    private static java.net.URL toUrl(String url) {
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new FrameworkException("Invalid grid.url: " + url, e);
        }
    }
}
