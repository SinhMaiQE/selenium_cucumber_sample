package com.crm.automation.app.models;

/**
 * One data-driven negative login case, loaded from {@code testdata/login.json}.
 * Add a JSON entry to add a test — no code change needed.
 */
public record LoginScenario(String id, String description, String email, String password, LoginOutcome expected) {

    public Credentials credentials() {
        return new Credentials(email, password);
    }

    /** Shown as the test-instance name in TestNG/Allure. */
    @Override
    public String toString() {
        return id + " - " + description;
    }
}
