package com.crm.automation.app.flows;

import com.crm.automation.app.data.TestData;
import com.crm.automation.app.models.Credentials;
import com.crm.automation.app.pages.DashboardPage;
import com.crm.automation.app.pages.LoginPage;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;

/**
 * Reusable multi-page business flows. Tests for other modules (Customers, Invoices...)
 * call {@code AuthFlow.loginAsAdmin()} as a precondition instead of re-scripting the login UI.
 */
public final class AuthFlow {

    private final WebDriver driver;

    public AuthFlow(WebDriver driver) {
        this.driver = driver;
    }

    @Step("Precondition: log in as {credentials}")
    public DashboardPage loginAs(Credentials credentials) {
        return new LoginPage(driver).open().loginAs(credentials);
    }

    public DashboardPage loginAsAdmin() {
        return loginAs(TestData.adminUser());
    }
}
