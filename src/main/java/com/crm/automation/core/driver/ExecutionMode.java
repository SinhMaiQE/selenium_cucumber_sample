package com.crm.automation.core.driver;

import com.crm.automation.core.exceptions.FrameworkException;

import java.util.Arrays;
import java.util.Locale;

/** Where browsers run: on this machine, or on a Selenium Grid / cloud provider. */
public enum ExecutionMode {
    LOCAL, REMOTE;

    public static ExecutionMode from(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new FrameworkException("Unknown execution mode '" + value + "'. Supported: "
                    + Arrays.toString(values()), e);
        }
    }
}
