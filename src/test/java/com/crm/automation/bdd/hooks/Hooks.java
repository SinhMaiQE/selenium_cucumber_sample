package com.crm.automation.bdd.hooks;

import com.crm.automation.core.lifecycle.TestLifecycle;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/** Cucumber lifecycle — delegates to the same {@link TestLifecycle} used by TestNG tests. */
public class Hooks {

    @Before(order = 0)
    public void startScenario(Scenario scenario) {
        TestLifecycle.start(scenario.getName());
    }

    /** Highest order runs first among @After hooks; keep this last so evidence is taken before quit. */
    @After(order = 0)
    public void finishScenario(Scenario scenario) {
        TestLifecycle.finish(scenario.getName(), scenario.isFailed());
    }
}
