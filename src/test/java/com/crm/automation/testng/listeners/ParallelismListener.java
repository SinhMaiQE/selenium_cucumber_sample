package com.crm.automation.testng.listeners;

import com.crm.automation.core.config.FrameworkConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IAlterSuiteListener;
import org.testng.xml.XmlSuite;

import java.util.List;

/**
 * Lets {@code -Dthreads=N} (or {@code THREADS=N}) control parallelism for every suite file,
 * so CI can scale without editing XML. Applies to test methods, data-provider rows and
 * Cucumber scenarios alike.
 */
public class ParallelismListener implements IAlterSuiteListener {

    private static final Logger LOG = LogManager.getLogger(ParallelismListener.class);

    @Override
    public void alter(List<XmlSuite> suites) {
        FrameworkConfig.get().source().find("threads").map(Integer::parseInt).ifPresent(threads -> {
            for (XmlSuite suite : suites) {
                suite.setThreadCount(threads);
                suite.setDataProviderThreadCount(threads);
                LOG.info("Suite '{}' parallelism set to {} threads", suite.getName(), threads);
            }
        });
    }
}
