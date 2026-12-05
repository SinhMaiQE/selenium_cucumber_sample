package com.crm.automation.app.models;

/** Login credentials. {@link #toString()} masks the password so it never leaks into logs/reports. */
public record Credentials(String email, String password) {

    public Credentials {
        email = email == null ? "" : email;
        password = password == null ? "" : password;
    }

    @Override
    public String toString() {
        return "Credentials[email=" + email + ", password=" + (password.isEmpty() ? "<empty>" : "******") + "]";
    }
}
