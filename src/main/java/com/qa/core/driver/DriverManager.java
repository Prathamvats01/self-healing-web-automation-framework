package com.qa.core.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Log4j2
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER_TL = new ThreadLocal<>();

    private DriverManager() {}

    public static void initDriver() {
        if (DRIVER_TL.get() != null) return;
        String  browser  = System.getProperty("browser",  "chrome").toLowerCase().trim();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        log.info("Launching {} | headless={}", browser.toUpperCase(), headless);
        WebDriver driver = switch (browser) {
            case "firefox" -> createFirefox(headless);
            case "edge"    -> createEdge(headless);
            default        -> createChrome(headless);
        };
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        DRIVER_TL.set(driver);
        log.info("WebDriver session started: {}", driver.getClass().getSimpleName());
    }

    public static WebDriver getDriver() {
        WebDriver d = DRIVER_TL.get();
        if (d == null) throw new IllegalStateException(
            "WebDriver not initialised. Call initDriver() first.");
        return d;
    }

    public static void quitDriver() {
        WebDriver d = DRIVER_TL.get();
        if (d != null) {
            log.info("Quitting WebDriver session");
            d.quit();
            DRIVER_TL.remove();
        }
    }

    private static WebDriver createChrome(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions();
        opts.addArguments(
            "--disable-infobars",
            "--disable-extensions",
            "--disable-notifications",
            "--disable-popup-blocking",
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--remote-allow-origins=*",
            "--disable-blink-features=AutomationControlled",
            "--incognito"
        );
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("credentials_enable_autosignin", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        prefs.put("autofill.profile_enabled", false);
        prefs.put("autofill.credit_card_enabled", false);
        prefs.put("profile.default_content_setting_values.notifications", 2);
        prefs.put("profile.default_content_settings.popups", 0);
        opts.setExperimentalOption("prefs", prefs);
        opts.setExperimentalOption("excludeSwitches",
            new String[]{"enable-automation", "enable-logging"});
        opts.setExperimentalOption("useAutomationExtension", false);
        if (headless) opts.addArguments("--headless=new", "--window-size=1920,1080");
        return new ChromeDriver(opts);
    }

    private static WebDriver createFirefox(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions opts = new FirefoxOptions();
        opts.addPreference("dom.webnotifications.enabled", false);
        opts.addPreference("signon.rememberSignons", false);
        if (headless) opts.addArguments("--headless", "--width=1920", "--height=1080");
        return new FirefoxDriver(opts);
    }

    private static WebDriver createEdge(boolean headless) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions opts = new EdgeOptions();
        opts.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--inprivate");
        if (headless) opts.addArguments("--headless=new", "--window-size=1920,1080");
        return new EdgeDriver(opts);
    }
}
