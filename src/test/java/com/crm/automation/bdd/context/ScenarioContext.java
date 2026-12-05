package com.crm.automation.bdd.context;

import com.crm.automation.app.flows.AuthFlow;
import com.crm.automation.app.pages.DashboardPage;
import com.crm.automation.app.pages.LoginPage;
import com.crm.automation.core.driver.DriverManager;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Per-scenario state shared between step-definition classes.
 * PicoContainer creates one instance per scenario and injects it into every
 * step class constructor — no static state, safe for parallel scenarios.
 */
public class ScenarioContext {

    private final Map<String, Object> values = new HashMap<>();

    private LoginPage loginPage;
    private DashboardPage dashboardPage;

    public WebDriver driver() {
        return DriverManager.getDriver();
    }

    // ─── Page objects (lazy: the driver is started by Hooks before the first step) ───

    public LoginPage loginPage() {
        if (loginPage == null) loginPage = new LoginPage(driver());
        return loginPage;
    }

    public DashboardPage dashboardPage() {
        if (dashboardPage == null) dashboardPage = new DashboardPage(driver());
        return dashboardPage;
    }

    public void setDashboardPage(DashboardPage dashboardPage) {
        this.dashboardPage = dashboardPage;
    }

    public AuthFlow authFlow() {
        return new AuthFlow(driver());
    }

    // ─── Free-form scenario data (e.g. an entity id created in one step, used in another) ───

    public void put(String key, Object value) {
        values.put(key, value);
    }

    public <T> Optional<T> get(String key, Class<T> type) {
        return Optional.ofNullable(values.get(key)).map(type::cast);
    }
}
