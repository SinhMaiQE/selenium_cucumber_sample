package com.crm.automation.core.lifecycle;

import com.crm.automation.core.config.FrameworkConfig;
import com.crm.automation.core.driver.DriverManager;
import com.crm.automation.core.reporting.Attachments;
import com.crm.automation.core.reporting.VideoRecorder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/**
 * Runner-agnostic start/finish of one test. Used by both TestNG ({@code BaseTest})
 * and Cucumber ({@code Hooks}) so the two runners behave identically.
 * <p>
 * Failure evidence is collected <b>before</b> the browser is closed.
 */
public final class TestLifecycle {

    private static final Logger LOG = LogManager.getLogger(TestLifecycle.class);

    private TestLifecycle() {
    }

    public static void start(String testName) {
        ThreadContext.put("test", testName);
        LOG.info(">> START  {}", testName);
        if (FrameworkConfig.get().videoOnFail()) {
            VideoRecorder.start();
        }
        DriverManager.start();
    }

    public static void finish(String testName, boolean failed) {
        FrameworkConfig cfg = FrameworkConfig.get();
        try {
            if (failed) {
                LOG.error("<< FAILED {}", testName);
                DriverManager.current().ifPresent(driver -> {
                    if (cfg.screenshotOnFail()) Attachments.screenshot(driver, testName);
                    if (cfg.pageSourceOnFail()) Attachments.pageSource(driver, testName);
                });
            } else {
                LOG.info("<< PASSED {}", testName);
            }
            if (cfg.videoOnFail()) {
                VideoRecorder.stop(testName, failed).ifPresent(Attachments::video);
            }
        } finally {
            DriverManager.quit();
            ThreadContext.remove("test");
        }
    }
}
