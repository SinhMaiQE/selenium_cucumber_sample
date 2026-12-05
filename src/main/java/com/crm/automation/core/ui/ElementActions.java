package com.crm.automation.core.ui;

import com.crm.automation.core.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * Reusable, locator-based DOM interactions with built-in explicit waits and
 * automatic retry on transient failures (stale element, click intercepted).
 * <p>
 * Works with {@link By} locators (not cached {@link WebElement}s) so every action
 * re-resolves the element — the root cause of most StaleElementReferenceExceptions.
 */
public class ElementActions {

    private static final Logger LOG = LogManager.getLogger(ElementActions.class);
    private static final int MAX_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 300;

    private final WebDriver driver;
    private final Waiter wait;

    public ElementActions(WebDriver driver, Waiter wait) {
        this.driver = driver;
        this.wait = wait;
    }

    // ═══════════════════════ CLICK & INPUT ═══════════════════════

    public void click(By locator) {
        LOG.debug("Click {}", locator);
        withRetry("click " + locator, () -> wait.clickable(locator).click());
    }

    public void type(By locator, String text) {
        LOG.debug("Type into {}", locator);
        withRetry("type into " + locator, () -> {
            WebElement el = wait.visible(locator);
            el.clear();
            if (text != null && !text.isEmpty()) {
                el.sendKeys(text);
            }
        });
    }

    public void clear(By locator) {
        withRetry("clear " + locator, () -> wait.visible(locator).clear());
    }

    public void pressKey(By locator, Keys key) {
        withRetry("press " + key.name(), () -> wait.visible(locator).sendKeys(key));
    }

    // ═══════════════════════ CHECKBOX & DROPDOWN ═══════════════════════

    public void setChecked(By locator, boolean checked) {
        withRetry("set checkbox " + locator, () -> {
            WebElement el = wait.clickable(locator);
            if (el.isSelected() != checked) {
                el.click();
            }
        });
    }

    public void selectByText(By locator, String text) {
        new Select(wait.visible(locator)).selectByVisibleText(text);
    }

    public void selectByValue(By locator, String value) {
        new Select(wait.visible(locator)).selectByValue(value);
    }

    public void selectByIndex(By locator, int index) {
        new Select(wait.visible(locator)).selectByIndex(index);
    }

    public String selectedText(By locator) {
        return new Select(wait.visible(locator)).getFirstSelectedOption().getText();
    }

    // ═══════════════════════ QUERIES ═══════════════════════

    public String text(By locator) {
        return withRetry("read text " + locator, () -> wait.visible(locator).getText().trim());
    }

    public String attribute(By locator, String name) {
        return withRetry("read attribute " + name, () -> wait.present(locator).getDomAttribute(name));
    }

    public String cssValue(By locator, String property) {
        return wait.visible(locator).getCssValue(property);
    }

    /** Waits up to the default timeout for visibility. Use for positive checks. */
    public boolean isDisplayed(By locator) {
        return wait.isVisibleWithin(locator, wait.defaultTimeout());
    }

    /** Waits up to {@code timeout}. Use a short timeout for negative ("should not appear") checks. */
    public boolean isDisplayed(By locator, Duration timeout) {
        return wait.isVisibleWithin(locator, timeout);
    }

    /** Checks the current DOM without waiting. */
    public boolean isPresentNow(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    public boolean isEnabled(By locator) {
        return wait.visible(locator).isEnabled();
    }

    public boolean isSelected(By locator) {
        return wait.present(locator).isSelected();
    }

    public List<WebElement> findAll(By locator) {
        return driver.findElements(locator);
    }

    public int count(By locator) {
        return driver.findElements(locator).size();
    }

    // ═══════════════════════ MOUSE ═══════════════════════

    public void hover(By locator) {
        new Actions(driver).moveToElement(wait.visible(locator)).perform();
    }

    public void doubleClick(By locator) {
        new Actions(driver).doubleClick(wait.clickable(locator)).perform();
    }

    public void rightClick(By locator) {
        new Actions(driver).contextClick(wait.clickable(locator)).perform();
    }

    public void dragAndDrop(By source, By target) {
        new Actions(driver).dragAndDrop(wait.visible(source), wait.visible(target)).perform();
    }

    // ═══════════════════════ JAVASCRIPT ═══════════════════════

    public void scrollTo(By locator) {
        executeJs("arguments[0].scrollIntoView({block: 'center'});", wait.present(locator));
    }

    public void jsClick(By locator) {
        executeJs("arguments[0].click();", wait.present(locator));
    }

    public void jsSetValue(By locator, String value) {
        executeJs("arguments[0].value = arguments[1];", wait.present(locator), value);
    }

    public Object executeJs(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    // ═══════════════════════ ALERTS / FRAMES / WINDOWS ═══════════════════════

    public String acceptAlert() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }

    public String dismissAlert() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.dismiss();
        return text;
    }

    public void switchToFrame(By frameLocator) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
    }

    public void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    /** Switches to the first window that is not the current one. */
    public void switchToNewWindow() {
        String current = driver.getWindowHandle();
        wait.until(d -> d.getWindowHandles().size() > 1);
        driver.getWindowHandles().stream()
                .filter(h -> !h.equals(current))
                .findFirst()
                .ifPresent(h -> driver.switchTo().window(h));
    }

    // ═══════════════════════ RETRY ═══════════════════════

    private void withRetry(String description, Runnable action) {
        withRetry(description, () -> {
            action.run();
            return null;
        });
    }

    private <T> T withRetry(String description, Supplier<T> action) {
        for (int attempt = 1; ; attempt++) {
            try {
                return action.get();
            } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                if (attempt >= MAX_ATTEMPTS) {
                    throw new FrameworkException("Failed to " + description
                            + " after " + MAX_ATTEMPTS + " attempts", e);
                }
                LOG.warn("{} failed ({}), retry {}/{}", description,
                        e.getClass().getSimpleName(), attempt, MAX_ATTEMPTS - 1);
                pause();
            }
        }
    }

    private static void pause() {
        try {
            Thread.sleep(RETRY_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
