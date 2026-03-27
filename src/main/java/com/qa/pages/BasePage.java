package com.qa.pages;

import com.qa.core.driver.DriverManager;
import com.qa.core.element.ElementFactory;
import com.qa.core.element.SmartElement;
import com.qa.core.wait.WaitManager;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.stream.Collectors;

@Log4j2
public abstract class BasePage {

    protected WebDriver driver;
    protected Actions   actions;

    protected BasePage() {
        this.driver  = DriverManager.getDriver();
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // ── Navigation ────────────────────────────────────────────────

    protected void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        driver.get(url);
        WaitManager.waitForPageLoad();
    }

    protected String getCurrentUrl() { return driver.getCurrentUrl(); }
    protected String getPageTitle()  { return driver.getTitle(); }

    // ── SmartElement interactions ─────────────────────────────────

    protected void click(SmartElement element) {
        element.waitUntilClickable().click();
    }

    protected void type(SmartElement element, String text) {
        element.clearAndType(text);
    }

    protected String getText(SmartElement element) {
        return element.getText();
    }

    protected boolean isDisplayed(SmartElement element) {
        return element.isDisplayed();
    }

    // ── By-based interactions ─────────────────────────────────────

    protected void click(By locator) {
        WaitManager.waitForClickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement el = WaitManager.waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected String getText(By locator) {
        return WaitManager.waitForVisible(locator).getText().trim();
    }

    protected List<String> getAllTexts(By locator) {
        return WaitManager.waitForAllVisible(locator)
            .stream().map(e -> e.getText().trim()).collect(Collectors.toList());
    }

    protected boolean isVisible(By locator) {
        try { return WaitManager.waitForVisible(locator, 3).isDisplayed(); }
        catch (Exception e) { return false; }
    }

    protected void selectByVisibleText(By locator, String text) {
        new Select(WaitManager.waitForVisible(locator)).selectByVisibleText(text);
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver)
            .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    // ── SmartElement factory shortcuts ────────────────────────────

    protected SmartElement smartButton(String dataTestId, String css, String text) {
        return ElementFactory.button(driver, dataTestId, css, text);
    }

    protected SmartElement smartInput(String id, String name, String placeholder) {
        return ElementFactory.input(driver, id, name, placeholder);
    }

    protected SmartElement smart(By primary, By... fallbacks) {
        return ElementFactory.create(driver, primary, fallbacks);
    }

    // ── Wait helpers ──────────────────────────────────────────────

    protected void waitForUrl(String urlFragment) {
        WaitManager.waitForUrlContains(urlFragment);
    }
}
