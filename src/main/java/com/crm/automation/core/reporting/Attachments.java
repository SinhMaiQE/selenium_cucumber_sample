package com.crm.automation.core.reporting;

import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Attaches evidence to the Allure report (works for both TestNG and Cucumber runs)
 * and keeps a copy on disk under {@code target/}.
 */
public final class Attachments {

    private static final Logger LOG = LogManager.getLogger(Attachments.class);
    private static final Path SCREENSHOT_DIR = Path.of("target", "screenshots");
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private Attachments() {
    }

    public static void screenshot(WebDriver driver, String testName) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot - " + testName, "image/png", new ByteArrayInputStream(png), ".png");
            Files.createDirectories(SCREENSHOT_DIR);
            Files.write(SCREENSHOT_DIR.resolve(fileName(testName, "png")), png);
        } catch (Exception e) {
            LOG.warn("Could not capture screenshot for '{}': {}", testName, e.getMessage());
        }
    }

    public static void pageSource(WebDriver driver, String testName) {
        try {
            String html = driver.getPageSource();
            Allure.addAttachment("Page source - " + testName, "text/html",
                    new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)), ".html");
        } catch (Exception e) {
            LOG.warn("Could not capture page source for '{}': {}", testName, e.getMessage());
        }
    }

    public static void video(Path file) {
        try {
            Allure.addAttachment("Video - " + file.getFileName(), "video/avi",
                    Files.newInputStream(file), ".avi");
        } catch (IOException e) {
            LOG.warn("Could not attach video {}: {}", file, e.getMessage());
        }
    }

    static String fileName(String testName, String extension) {
        String safe = testName.replaceAll("[^a-zA-Z0-9._-]+", "_");
        if (safe.length() > 80) safe = safe.substring(0, 80);
        return safe + "_" + LocalDateTime.now().format(TS) + "." + extension;
    }
}
