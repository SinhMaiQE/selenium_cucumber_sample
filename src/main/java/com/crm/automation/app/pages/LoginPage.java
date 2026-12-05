package com.crm.automation.app.pages;

import com.crm.automation.app.models.Credentials;
import com.crm.automation.app.routes.Routes;
import com.crm.automation.core.ui.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** CRM login page. */
public class LoginPage extends BasePage {

    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By REMEMBER_ME = By.id("remember");
    private static final By ERROR_ALERT = By.cssSelector("div.alert-danger");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Login page")
    public LoginPage open() {
        openPath(Routes.LOGIN);
        return this;
    }

    @Override
    public boolean isLoaded() {
        return currentUrl().contains(Routes.LOGIN) && ui.isDisplayed(LOGIN_BUTTON);
    }

    // ═══════════════════════ ACTIONS ═══════════════════════

    @Step("Enter email: {email}")
    public LoginPage enterEmail(String email) {
        ui.type(EMAIL_INPUT, email);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        ui.type(PASSWORD_INPUT, password);
        return this;
    }

    @Step("Tick 'Remember me'")
    public LoginPage tickRememberMe() {
        ui.setChecked(REMEMBER_ME, true);
        return this;
    }

    @Step("Click Login")
    public void submit() {
        ui.click(LOGIN_BUTTON);
    }

    /** Happy path: logs in and lands on the dashboard. */
    @Step("Login as {credentials}")
    public DashboardPage loginAs(Credentials credentials) {
        attemptLogin(credentials);
        return new DashboardPage(driver);
    }

    /** Submits credentials without assuming the outcome (for negative tests). */
    @Step("Attempt login with {credentials}")
    public LoginPage attemptLogin(Credentials credentials) {
        enterEmail(credentials.email());
        enterPassword(credentials.password());
        submit();
        return this;
    }

    // ═══════════════════════ QUERIES ═══════════════════════

    public boolean isErrorMessageDisplayed() {
        return ui.isDisplayed(ERROR_ALERT);
    }

    public String errorMessage() {
        return ui.text(ERROR_ALERT);
    }

    public boolean isPasswordMasked() {
        return "password".equals(ui.attribute(PASSWORD_INPUT, "type"));
    }

    public boolean isLoginButtonDisplayed() {
        return ui.isDisplayed(LOGIN_BUTTON);
    }
}
