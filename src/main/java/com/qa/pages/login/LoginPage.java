package com.qa.pages.login;

import com.qa.core.element.SmartElement;
import com.qa.pages.BasePage;
import com.qa.pages.product.ProductsPage;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;

@Log4j2
public class LoginPage extends BasePage {

    // Primary: data-test attr (most stable on SauceDemo)
    // Fallbacks: id → name → placeholder → css
    private final SmartElement usernameField = smartInput("user-name", "user-name", "Username");
    private final SmartElement passwordField = smartInput("password",  "password",  "Password");

    private final SmartElement loginButton = smart(
        By.cssSelector("[data-test='login-button']"),
        By.id("login-button"),
        By.cssSelector("input[type='submit']"),
        By.xpath("//input[@value='Login']")
    );

    private final SmartElement errorMessage = smart(
        By.cssSelector("[data-test='error']"),
        By.cssSelector(".error-message-container h3"),
        By.xpath("//h3[contains(@class,'error')]")
    );

    @Step("Open SauceDemo login page: {url}")
    public LoginPage open(String url) {
        navigateTo(url);
        return this;
    }

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        type(usernameField, username);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        type(passwordField, password);
        return this;
    }

    @Step("Click Login button")
    public ProductsPage clickLogin() {
        click(loginButton);
        return new ProductsPage();
    }

    @Step("Login as '{username}'")
    public ProductsPage loginAs(String username, String password) {
        return enterUsername(username).enterPassword(password).clickLogin();
    }

    @Step("Login and expect failure")
    public LoginPage loginExpectingFailure(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        click(loginButton);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(usernameField) && isDisplayed(loginButton);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }
}
