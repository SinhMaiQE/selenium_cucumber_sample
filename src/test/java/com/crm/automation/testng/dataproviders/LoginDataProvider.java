package com.crm.automation.testng.dataproviders;

import com.crm.automation.app.data.TestData;
import org.testng.annotations.DataProvider;

/** Data providers backed by JSON test data; shared by any test class via {@code dataProviderClass}. */
public final class LoginDataProvider {

    public static final String INVALID_LOGINS = "invalidLogins";
    public static final String SECURITY_PAYLOADS = "securityPayloads";

    private LoginDataProvider() {
    }

    @DataProvider(name = INVALID_LOGINS, parallel = true)
    public static Object[][] invalidLogins() {
        return TestData.invalidLogins().stream()
                .map(scenario -> new Object[]{scenario})
                .toArray(Object[][]::new);
    }

    @DataProvider(name = SECURITY_PAYLOADS, parallel = true)
    public static Object[][] securityPayloads() {
        return TestData.securityPayloads().stream()
                .map(payload -> new Object[]{payload})
                .toArray(Object[][]::new);
    }
}
