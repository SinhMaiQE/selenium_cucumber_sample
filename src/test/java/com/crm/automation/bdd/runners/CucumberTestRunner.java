package com.crm.automation.bdd.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Runs all feature files through TestNG. Scenarios execute in parallel
 * (thread count = surefire {@code dataproviderthreadcount}, i.e. {@code -Dthreads=N}).
 * <p>
 * Filter at runtime with {@code -Dcucumber.filter.tags="@smoke and not @wip"}.
 */
@CucumberOptions(
        features = "classpath:features",
        glue = "com.crm.automation.bdd",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true
)
public class CucumberTestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
