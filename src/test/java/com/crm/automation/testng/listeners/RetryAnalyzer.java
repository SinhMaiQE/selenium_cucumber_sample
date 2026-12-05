package com.crm.automation.testng.listeners;

import com.crm.automation.core.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test up to {@code retry.count} times (config, default 1; 0 disables).
 * Retries hide flakiness — check the Allure "Retries" tab and fix the root cause.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);

    private final int maxRetries = FrameworkConfig.get().retryCount();
    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < maxRetries) {
            attempts++;
            LOG.warn("Retrying '{}' - attempt {}/{}", result.getName(), attempts, maxRetries);
            return true;
        }
        return false;
    }
}
