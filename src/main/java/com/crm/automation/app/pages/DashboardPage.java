package com.crm.automation.app.pages;

import com.crm.automation.app.routes.Routes;
import com.crm.automation.core.ui.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

/** CRM admin dashboard (landing page after login). */
public class DashboardPage extends BasePage {

    private static final By DASHBOARD_MENU = By.xpath("//span[normalize-space()='Dashboard']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    /** Waits up to the default timeout. Use for positive checks. */
    @Override
    @Step("Verify Dashboard is displayed")
    public boolean isLoaded() {
        return isLoaded(wait.defaultTimeout());
    }

    /** Waits up to {@code timeout}. Use a short timeout to assert the dashboard is NOT reachable. */
    public boolean isLoaded(Duration timeout) {
        // The login URL also starts with /admin/, so the URL alone isn't proof of a session.
        return ui.isDisplayed(DASHBOARD_MENU, timeout)
                && currentUrl().contains(Routes.DASHBOARD)
                && !currentUrl().contains(Routes.LOGIN);
    }
}
