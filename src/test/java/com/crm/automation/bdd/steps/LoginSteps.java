package com.crm.automation.bdd.steps;

import com.crm.automation.app.data.TestData;
import com.crm.automation.app.models.Credentials;
import com.crm.automation.bdd.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

/** Step definitions for login.feature. Thin glue: all UI logic lives in page objects. */
public class LoginSteps {

    private final ScenarioContext context;

    public LoginSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        context.loginPage().open();
    }

    @Given("I am logged in as admin")
    public void iAmLoggedInAsAdmin() {
        context.setDashboardPage(context.authFlow().loginAsAdmin());
    }

    @When("I login with valid admin credentials")
    public void iLoginWithValidAdminCredentials() {
        context.setDashboardPage(context.loginPage().loginAs(TestData.adminUser()));
    }

    @When("I login with email {string} and password {string}")
    public void iLoginWithEmailAndPassword(String email, String password) {
        context.loginPage().attemptLogin(new Credentials(email, password));
    }

    @Then("I should be redirected to the dashboard")
    public void iShouldBeRedirectedToTheDashboard() {
        assertThat(context.dashboardPage().isLoaded()).as("Dashboard displayed").isTrue();
    }

    @Then("the page title should contain {string}")
    public void thePageTitleShouldContain(String expected) {
        assertThat(context.driver().getTitle()).as("Page title").contains(expected);
    }

    @Then("I should see a login error message")
    public void iShouldSeeALoginErrorMessage() {
        assertThat(context.loginPage().isErrorMessageDisplayed()).as("Login error message").isTrue();
    }

    @Then("I should stay on the login page")
    public void iShouldStayOnTheLoginPage() {
        assertThat(context.loginPage().isLoaded()).as("Still on login page").isTrue();
    }
}
