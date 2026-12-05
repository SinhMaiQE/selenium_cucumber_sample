package com.crm.automation.core.exceptions;

/**
 * Unchecked exception for framework-level failures (configuration, driver setup, data loading...).
 * Distinguishes infrastructure problems from genuine test assertion failures.
 */
public class FrameworkException extends RuntimeException {

    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
