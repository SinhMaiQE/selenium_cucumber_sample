package com.crm.automation.app.models;

/** Expected result of a failed login attempt. */
public enum LoginOutcome {
    /** Server rejects the credentials and shows an error banner. */
    ERROR_MESSAGE,
    /** Client-side validation blocks submission; user stays on the login page. */
    STAY_ON_LOGIN_PAGE
}
