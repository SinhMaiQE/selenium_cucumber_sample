package com.crm.automation.testng.listeners;

import com.crm.automation.core.config.FrameworkConfig;
import com.crm.automation.core.reporting.AllureEnvironmentWriter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * Suite-level reporting only. Per-test lifecycle (driver, screenshots, video) lives in
 * {@code TestLifecycle} so it runs <i>before</i> the browser is closed.
 */
public class ExecutionListener implements ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(ExecutionListener.class);

    @Override
    public void onStart(ISuite suite) {
        FrameworkConfig cfg = FrameworkConfig.get();
        LOG.info("=== Suite '{}' | env={} | browser={} | headless={} | execution={} ===",
                suite.getName(), cfg.environment(), cfg.browser(), cfg.headless(), cfg.executionMode());
        AllureEnvironmentWriter.write();
    }

    @Override
    public void onFinish(ISuite suite) {
        LOG.info("=== Suite '{}' finished ===", suite.getName());
    }
}
