package com.qa.utils.screenshot;

import com.qa.core.driver.DriverManager;
import io.qameta.allure.Allure;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Log4j2
public final class ScreenshotUtil {

    private static final String DIR = "target/screenshots/";
    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {}

    /**
     * Save screenshot bytes to disk.
     * Returns the absolute path of the saved file.
     */
    public static String save(byte[] bytes, String testName) {
        try {
            Path dir = Paths.get(DIR);
            Files.createDirectories(dir);
            String safeName = testName
                .replaceAll("[^a-zA-Z0-9_\\-]", "_")
                .substring(0, Math.min(testName.length(), 80));
            String fileName = safeName + "_" + LocalDateTime.now().format(FMT) + ".png";
            Path dest = dir.resolve(fileName);
            Files.write(dest, bytes);
            return dest.toAbsolutePath().toString();
        } catch (IOException e) {
            log.error("Could not save screenshot: {}", e.getMessage());
            return "save-failed";
        }
    }

    /**
     * Capture from current driver, attach to Allure, save to disk.
     */
    public static void captureAndAttach(String label) {
        try {
            byte[] bytes = ((TakesScreenshot) DriverManager.getDriver())
                .getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(label, "image/png",
                new ByteArrayInputStream(bytes), "png");
            String path = save(bytes, label);
            log.info("Screenshot captured: {}", path);
        } catch (Exception e) {
            log.warn("Screenshot capture failed: {}", e.getMessage());
        }
    }
}
