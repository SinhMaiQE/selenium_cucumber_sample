package com.crm.automation.testng.tests.login;

import com.crm.automation.app.data.TestData;
import com.crm.automation.app.models.Credentials;
import com.crm.automation.app.models.LoginScenario;
import com.crm.automation.app.pages.DashboardPage;
import com.crm.automation.app.pages.LoginPage;
import com.crm.automation.core.config.FrameworkConfig;
import com.crm.automation.testng.base.BaseTest;
import com.crm.automation.testng.dataproviders.LoginDataProvider;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static com.crm.automation.testng.base.TestGroups.LOGIN;
import static com.crm.automation.testng.base.TestGroups.REGRESSION;
import static com.crm.automation.testng.base.TestGroups.SECURITY;
import static com.crm.automation.testng.base.TestGroups.SMOKE;
import static com.crm.automation.testng.base.TestGroups.UI;
import static org.assertj.core.api.Assertions.assertThat;

@Epic("CRM Application")
@Feature("Login")
public class LoginTest extends BaseTest {

    /**
     * Page objects are created per test, never stored in fields: with parallel="methods"
     * every thread shares one test-class instance, so a field would race between threads.
     */
    private LoginPage openLoginPage() {
        return new LoginPage(driver()).open();
    }

    // ═══════════════════════ POSITIVE ═══════════════════════

    @Test(groups = {SMOKE, REGRESSION, LOGIN},
            description = "TC01 - Login successfully with valid credentials")
    @Severity(SeverityLevel.BLOCKER)
    public void loginWithValidCredentials() {
        LoginPage loginPage = openLoginPage();
        DashboardPage dashboard = loginPage.loginAs(TestData.adminUser());

        assertThat(dashboard.isLoaded())
                .as("Dashboard should be displayed after successful login")
                .isTrue();
    }

    @Test(groups = {REGRESSION, LOGIN},
            description = "TC02 - Dashboard title is correct after login")
    @Severity(SeverityLevel.NORMAL)
    public void dashboardTitleAfterLogin() {
        LoginPage loginPage = openLoginPage();
        DashboardPage dashboard = loginPage.loginAs(TestData.adminUser());

        assertThat(dashboard.isLoaded()).as("Dashboard loaded").isTrue();
        assertThat(dashboard.title()).as("Dashboard page title").contains("Dashboard");
    }

    // ═══════════════════════ NEGATIVE (data-driven from testdata/login.json) ═══════════════════════

    @Test(groups = {REGRESSION, LOGIN},
            description = "TC03-TC08 - Login fails with invalid or missing credentials",
            dataProvider = LoginDataProvider.INVALID_LOGINS, dataProviderClass = LoginDataProvider.class)
    @Severity(SeverityLevel.CRITICAL)
    public void loginFailsWithInvalidCredentials(LoginScenario scenario) {
        LoginPage loginPage = openLoginPage();
        loginPage.attemptLogin(scenario.credentials());

        switch (scenario.expected()) {
            case ERROR_MESSAGE -> assertThat(loginPage.isErrorMessageDisplayed())
                    .as("[%s] error message should be displayed", scenario.id())
                    .isTrue();
            case STAY_ON_LOGIN_PAGE -> assertThat(loginPage.isLoaded())
                    .as("[%s] should stay on the login page", scenario.id())
                    .isTrue();
        }
    }

    // ═══════════════════════ UI ═══════════════════════

    @Test(groups = {REGRESSION, LOGIN, UI}, description = "TC09 - Password field is masked")
    @Severity(SeverityLevel.MINOR)
    public void passwordFieldIsMasked() {
        LoginPage loginPage = openLoginPage();
        assertThat(loginPage.isPasswordMasked()).as("password input type").isTrue();
    }

    @Test(groups = {SMOKE, REGRESSION, LOGIN, UI}, description = "TC10 - Login button is visible")
    @Severity(SeverityLevel.MINOR)
    public void loginButtonIsDisplayed() {
        LoginPage loginPage = openLoginPage();
        assertThat(loginPage.isLoginButtonDisplayed()).as("Login button visible").isTrue();
    }

    @Test(groups = {REGRESSION, LOGIN, UI}, description = "TC11 - Login page title contains 'Login'")
    @Severity(SeverityLevel.MINOR)
    public void loginPageTitle() {
        LoginPage loginPage = openLoginPage();
        assertThat(loginPage.title()).as("Login page title").isNotBlank().contains("Login");
    }

    // ═══════════════════════ SECURITY (data-driven) ═══════════════════════

    @Test(groups = {REGRESSION, LOGIN, SECURITY},
            description = "TC12-TC13 - Injection payloads must not bypass login",
            dataProvider = LoginDataProvider.SECURITY_PAYLOADS, dataProviderClass = LoginDataProvider.class)
    @Severity(SeverityLevel.BLOCKER)
    public void injectionPayloadDoesNotBypassLogin(String payload) {
        LoginPage loginPage = openLoginPage();
        String validPassword = TestData.adminUser().password();
        loginPage.attemptLogin(new Credentials(payload, validPassword));

        assertThat(new DashboardPage(driver()).isLoaded(FrameworkConfig.get().shortWait()))
                .as("Payload '%s' must not grant access to the Dashboard", payload)
                .isFalse();
    }
}
