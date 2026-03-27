package com.qa.hooks;

import com.qa.core.driver.DriverManager;
import com.qa.utils.config.ConfigManager;
import com.qa.utils.screenshot.ScreenshotUtil;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.ByteArrayInputStream;

@Log4j2
public class Hooks {

    private static final String LINE = "========================================";

    @Before(order = 1)
    public void setUp(Scenario scenario) {
        log.info(LINE);
        log.info("SCENARIO START  : {}", scenario.getName());
        log.info("Tags            : {}", scenario.getSourceTagNames());
        log.info("Feature         : {}", scenario.getUri());
        log.info(LINE);

        DriverManager.initDriver();
        String url = ConfigManager.getInstance().baseUrl();
        log.info("Navigating to   : {}", url);
        DriverManager.getDriver().get(url);
    }

    @AfterStep
    public void afterStep(Scenario scenario) {
        // Attach screenshot after every FAILED step for step-level debugging
        if (scenario.isFailed()) {
            captureScreenshot(scenario, "Step Failure");
        }
    }

    @After(order = 1)
    public void tearDown(Scenario scenario) {
        String status = scenario.isFailed() ? "FAILED" : "PASSED";

        if (scenario.isFailed()) {
            log.error("SCENARIO FAILED : {}", scenario.getName());
            log.error("Current URL     : {}", safeGetUrl());
            log.error("Page Title      : {}", safeGetTitle());
            // Final screenshot on failure
            captureScreenshot(scenario, "Final Failure Screenshot");
        }

        log.info(LINE);
        log.info("SCENARIO {}  : {}", status, scenario.getName());
        log.info(LINE);

        DriverManager.quitDriver();
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void captureScreenshot(Scenario scenario, String label) {
        try {
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                .getScreenshotAs(OutputType.BYTES);

            // 1. Attach to Cucumber HTML report
            scenario.attach(screenshot, "image/png", label + ": " + scenario.getName());

            // 2. Attach to Allure report
            Allure.addAttachment(label, "image/png",
                new ByteArrayInputStream(screenshot), "png");

            // 3. Save to target/screenshots/ for direct file access
            String filePath = ScreenshotUtil.save(screenshot, scenario.getName());
            log.info("Screenshot saved: {}", filePath);

        } catch (Exception e) {
            log.error("Screenshot capture failed: {}", e.getMessage());
        }
    }

    private String safeGetUrl() {
        try { return DriverManager.getDriver().getCurrentUrl(); }
        catch (Exception e) { return "unavailable"; }
    }

    private String safeGetTitle() {
        try { return DriverManager.getDriver().getTitle(); }
        catch (Exception e) { return "unavailable"; }
    }
}
