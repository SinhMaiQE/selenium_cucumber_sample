package com.crm.automation.core.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Explicit-wait helper bound to one driver. All synchronisation in the framework goes through here.
 */
public class Waiter {

    private final WebDriver driver;
    private final Duration defaultTimeout;

    public Waiter(WebDriver driver, Duration defaultTimeout) {
        this.driver = driver;
        this.defaultTimeout = defaultTimeout;
    }

    public <T> T until(ExpectedCondition<T> condition) {
        return until(condition, defaultTimeout);
    }

    public <T> T until(ExpectedCondition<T> condition, Duration timeout) {
        return new WebDriverWait(driver, timeout).until(condition);
    }

    /** Like {@link #until} but returns {@code false} instead of throwing on timeout. */
    public boolean holdsWithin(ExpectedCondition<?> condition, Duration timeout) {
        try {
            Object result = until(condition, timeout);
            return result != null && !Boolean.FALSE.equals(result);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public WebElement visible(By locator) {
        return until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement clickable(By locator) {
        return until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement present(By locator) {
        return until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public boolean invisible(By locator) {
        return until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean isVisibleWithin(By locator, Duration timeout) {
        return holdsWithin(ExpectedConditions.visibilityOfElementLocated(locator), timeout);
    }

    public void urlContains(String fragment) {
        until(ExpectedConditions.urlContains(fragment));
    }

    public void titleContains(String fragment) {
        until(ExpectedConditions.titleContains(fragment));
    }

    public void pageLoaded() {
        until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    public Duration defaultTimeout() {
        return defaultTimeout;
    }
}
