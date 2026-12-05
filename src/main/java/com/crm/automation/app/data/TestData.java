package com.crm.automation.app.data;

import com.crm.automation.app.models.Credentials;
import com.crm.automation.app.models.LoginScenario;
import com.crm.automation.core.config.ConfigSource;
import com.crm.automation.core.config.FrameworkConfig;
import com.crm.automation.core.data.JsonDataReader;

import java.util.List;

/**
 * Single entry point for CRM test data.
 * <ul>
 *     <li>Accounts come from config (per environment, overridable by env vars such as
 *     {@code USER_ADMIN_PASSWORD}) so secrets never need to be committed.</li>
 *     <li>Scenario data comes from JSON files under {@code testdata/}.</li>
 * </ul>
 */
public final class TestData {

    private static final String LOGIN_FILE = "testdata/login.json";

    private TestData() {
    }

    public static Credentials adminUser() {
        ConfigSource cfg = FrameworkConfig.get().source();
        return new Credentials(cfg.require("user.admin.email"), cfg.require("user.admin.password"));
    }

    public static List<LoginScenario> invalidLogins() {
        return login().getList("invalidLogins", LoginScenario.class);
    }

    public static List<String> securityPayloads() {
        return login().getList("securityPayloads", String.class);
    }

    private static JsonDataReader login() {
        return JsonDataReader.fromClasspath(LOGIN_FILE);
    }
}
