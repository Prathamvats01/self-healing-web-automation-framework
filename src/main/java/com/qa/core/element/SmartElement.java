package com.qa.core.element;

import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * SmartElement — Self-Healing Locator Engine.
 *
 * When the primary locator fails, the engine automatically tries fallbacks
 * in priority order and logs every healing event so you can see exactly
 * what broke and what fixed it.
 *
 * Healing priority: data-test → id → name → CSS → aria-label → XPath
 */
@Log4j2
public class SmartElement {

    private final WebDriver             driver;
    private final By                    primaryLocator;
    private final Map<String, By>       fallbackLocators;
    private final FluentWait<WebDriver> wait;
    private       By                    lastSuccessfulLocator;

    private static final int TIMEOUT_SEC     = 10;
    private static final int POLL_MS         = 300;
    private static final int MAX_RETRIES     = 3;

    private SmartElement(WebDriver driver, By primary) {
        this.driver           = driver;
        this.primaryLocator   = primary;
        this.fallbackLocators = new LinkedHashMap<>();
        this.wait             = new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(TIMEOUT_SEC))
            .pollingEvery(Duration.ofMillis(POLL_MS))
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class);
    }

    public static SmartElement of(WebDriver driver, By primary) {
        return new SmartElement(driver, primary);
    }

    public SmartElement withFallback(String label, By locator) {
        fallbackLocators.put(label, locator);
        return this;
    }

    public SmartElement withFallback(By locator) {
        fallbackLocators.put(locator.toString(), locator);
        return this;
    }

    // ── Resolve element with healing ─────────────────────────────

    public WebElement resolve() {
        // Try cached healed locator first (hot path after first heal)
        if (lastSuccessfulLocator != null && !lastSuccessfulLocator.equals(primaryLocator)) {
            try {
                WebElement el = findWithWait(lastSuccessfulLocator);
                log.debug("Resolved via cached healed locator: {}", lastSuccessfulLocator);
                return el;
            } catch (Exception ignored) {
                lastSuccessfulLocator = null;
            }
        }
        // Try primary
        try {
            WebElement el = findWithWait(primaryLocator);
            lastSuccessfulLocator = primaryLocator;
            return el;
        } catch (Exception primaryEx) {
            log.warn("Primary locator FAILED [{}] — attempting self-heal...", primaryLocator);
        }
        // Try fallbacks in order
        for (Map.Entry<String, By> entry : fallbackLocators.entrySet()) {
            try {
                WebElement el = findWithWait(entry.getValue());
                lastSuccessfulLocator = entry.getValue();
                log.warn("SELF-HEALED via [{}] -> {}  |  Update your primary locator.",
                    entry.getKey(), entry.getValue());
                return el;
            } catch (Exception ignored) {
                log.debug("  Fallback [{}] failed", entry.getKey());
            }
        }
        throw new NoSuchElementException(
            "SmartElement HEAL FAILED — primary [" + primaryLocator + "] and "
                + fallbackLocators.size() + " fallback(s) all failed. Page: [" + driver.getTitle() + "]");
    }

    public List<WebElement> resolveAll() {
        By effective = lastSuccessfulLocator != null ? lastSuccessfulLocator : primaryLocator;
        try { return driver.findElements(effective); }
        catch (Exception e) { return List.of(); }
    }

    // ── Actions ──────────────────────────────────────────────────

    public void click() {
        executeWithRetry(el -> { el.click(); return null; }, "click");
    }

    public void jsClick() {
        executeWithRetry(el -> {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
            return null;
        }, "jsClick");
    }

    public void type(String text) {
        executeWithRetry(el -> { el.clear(); el.sendKeys(text); return null; }, "type");
    }

    public void clearAndType(String text) {
        executeWithRetry(el -> {
            el.sendKeys(Keys.CONTROL + "a");
            el.sendKeys(Keys.DELETE);
            el.sendKeys(text);
            return null;
        }, "clearAndType");
    }

    public String getText() {
        return executeWithRetry(WebElement::getText, "getText");
    }

    public String getAttribute(String attr) {
        return executeWithRetry(el -> el.getAttribute(attr), "getAttribute");
    }

    public boolean isDisplayed() {
        try { return resolve().isDisplayed(); } catch (Exception e) { return false; }
    }

    public boolean isEnabled() {
        try { return resolve().isEnabled(); } catch (Exception e) { return false; }
    }

    public SmartElement waitUntilClickable() {
        wait.until(ExpectedConditions.elementToBeClickable(resolve()));
        return this;
    }

    // ── Internal helpers ─────────────────────────────────────────

    private WebElement findWithWait(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private <T> T executeWithRetry(Function<WebElement, T> action, String name) {
        for (int i = 1; i <= MAX_RETRIES; i++) {
            try { return action.apply(resolve()); }
            catch (StaleElementReferenceException e) {
                log.warn("Stale on [{}] attempt {}/{}", name, i, MAX_RETRIES);
                lastSuccessfulLocator = null;
                if (i == MAX_RETRIES) throw e;
            }
        }
        throw new IllegalStateException("executeWithRetry exhausted: " + name);
    }
}
