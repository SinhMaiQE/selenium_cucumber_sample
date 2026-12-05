package com.crm.automation.core.ui;

import com.crm.automation.core.config.FrameworkConfig;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

/**
 * Base for all page objects.
 * <p>
 * Pages expose <b>business-level</b> methods (e.g. {@code loginAs(user)}) and keep locators private.
 * DOM mechanics are delegated to {@link ElementActions} (composition over a 400-line base class),
 * and navigation between pages returns the next page object.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final FrameworkConfig config;
    protected final Waiter wait;
    protected final ElementActions ui;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.config = FrameworkConfig.get();
        this.wait = new Waiter(driver, config.explicitWait());
        this.ui = new ElementActions(driver, wait);
    }

    /** Whether this page is currently displayed. Implementations should wait for a unique marker. */
    public abstract boolean isLoaded();

    public String title() {
        return driver.getTitle();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    /** Opens a path relative to the configured {@code base.url}. */
    @Step("Navigate to {path}")
    protected void openPath(String path) {
        driver.get(config.baseUrl() + (path.startsWith("/") ? path : "/" + path));
        wait.pageLoaded();
    }
}
