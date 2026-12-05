package com.crm.automation.testng.base;

import com.crm.automation.core.driver.DriverManager;
import com.crm.automation.core.lifecycle.TestLifecycle;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Base for TestNG UI tests: one fresh browser per test method (parallel-safe).
 * {@code alwaysRun = true} keeps setup/teardown active when running a subset of groups.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startTest(Method method) {
        TestLifecycle.start(testName(method.getDeclaringClass().getSimpleName(), method.getName()));
    }

    @AfterMethod(alwaysRun = true)
    public void finishTest(ITestResult result) {
        TestLifecycle.finish(
                testName(result.getTestClass().getRealClass().getSimpleName(), result.getMethod().getMethodName()),
                result.getStatus() == ITestResult.FAILURE);
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    private static String testName(String className, String methodName) {
        return className + "." + methodName;
    }
}
