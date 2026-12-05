package com.crm.automation.core.driver;

import com.crm.automation.core.exceptions.FrameworkException;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Arrays;
import java.util.Locale;

/**
 * Supported browsers. Each constant knows how to build its own options and local driver,
 * so adding a browser means adding one constant — nothing else changes (open/closed).
 */
public enum BrowserType {

    CHROME {
        @Override
        public MutableCapabilities options(boolean headless) {
            ChromeOptions options = new ChromeOptions();
            if (headless) options.addArguments("--headless=new");
            options.addArguments("--disable-notifications", "--disable-search-engine-choice-screen");
            return options;
        }

        @Override
        WebDriver createLocal(MutableCapabilities options) {
            return new ChromeDriver((ChromeOptions) options);
        }
    },

    FIREFOX {
        @Override
        public MutableCapabilities options(boolean headless) {
            FirefoxOptions options = new FirefoxOptions();
            if (headless) options.addArguments("-headless");
            return options;
        }

        @Override
        WebDriver createLocal(MutableCapabilities options) {
            return new FirefoxDriver((FirefoxOptions) options);
        }
    },

    EDGE {
        @Override
        public MutableCapabilities options(boolean headless) {
            EdgeOptions options = new EdgeOptions();
            if (headless) options.addArguments("--headless=new");
            options.addArguments("--disable-notifications");
            return options;
        }

        @Override
        WebDriver createLocal(MutableCapabilities options) {
            return new EdgeDriver((EdgeOptions) options);
        }
    };

    /** Browser capabilities; used for both local drivers and Grid sessions. */
    public abstract MutableCapabilities options(boolean headless);

    abstract WebDriver createLocal(MutableCapabilities options);

    public static BrowserType from(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new FrameworkException("Unsupported browser '" + name + "'. Supported: "
                    + Arrays.toString(values()), e);
        }
    }
}
