package com.qa.core.wait;

import com.qa.core.driver.DriverManager;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

@Log4j2
public final class WaitManager {

    public static final int DEFAULT_TIMEOUT = 15;
    public static final int SHORT_TIMEOUT   = 5;
    public static final int LONG_TIMEOUT    = 30;
    private static final int POLL_MS        = 300;

    private WaitManager() {}

    public static WebElement waitForVisible(By locator) {
        return getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisible(By locator, int timeoutSec) {
        return getWait(timeoutSec).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisible(WebElement element) {
        return getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.visibilityOf(element));
    }

    public static List<WebElement> waitForAllVisible(By locator) {
        return getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static boolean waitForInvisible(By locator) {
        return getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static WebElement waitForClickable(By locator) {
        return getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForClickable(WebElement element) {
        return getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.elementToBeClickable(element));
    }

    public static WebElement waitForPresence(By locator) {
        return getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static void waitForUrlContains(String fragment) {
        getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.urlContains(fragment));
    }

    public static void waitForTextInElement(By locator, String text) {
        getWait(DEFAULT_TIMEOUT).until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public static void waitForPageLoad() {
        getWait(LONG_TIMEOUT).until(driver ->
            ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete"));
    }

    public static <T> T waitFor(ExpectedCondition<T> condition, int timeoutSec) {
        return getFluentWait(timeoutSec).until(condition);
    }

    private static WebDriverWait getWait(int seconds) {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(seconds));
    }

    private static FluentWait<WebDriver> getFluentWait(int seconds) {
        return new FluentWait<>(DriverManager.getDriver())
            .withTimeout(Duration.ofSeconds(seconds))
            .pollingEvery(Duration.ofMillis(POLL_MS))
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class);
    }
}
