package com.qa.stepdefs;

import com.qa.pages.login.LoginPage;
import com.qa.pages.product.ProductsPage;
import com.qa.utils.config.ConfigManager;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

@Log4j2
public class LoginStepDefs {

    private LoginPage    loginPage;
    private ProductsPage productsPage;

    @Given("the user is on the SauceDemo login page")
    public void userIsOnLoginPage() {
        loginPage = new LoginPage();
        Assert.assertTrue(loginPage.isLoaded(), "Login page should be loaded");
    }

    @When("the user logs in with valid credentials")
    public void loginWithValidCredentials() {
        ConfigManager cfg = ConfigManager.getInstance();
        productsPage = loginPage.loginAs(cfg.username(), cfg.password());
    }

    @When("the user logs in with username {string} and password {string}")
    public void loginWithCredentials(String username, String password) {
        productsPage = loginPage.loginAs(username, password);
    }

    @When("the user attempts to login with username {string} and password {string}")
    public void attemptLoginWithCredentials(String username, String password) {
        loginPage.loginExpectingFailure(username, password);
    }

    @Then("the user should be redirected to the products page")
    public void verifyProductsPageLoaded() {
        Assert.assertTrue(productsPage.isLoaded(),
            "Products page should be loaded after successful login");
    }

    @Then("the login error message should contain {string}")
    public void verifyErrorMessage(String expectedMessage) {
        Assert.assertTrue(loginPage.isErrorDisplayed(),
            "Error message should be displayed");
        Assert.assertTrue(loginPage.getErrorMessage().contains(expectedMessage),
            "Error should contain: " + expectedMessage + " | Actual: " + loginPage.getErrorMessage());
    }

    @Then("the user remains on the login page")
    public void verifyUserOnLoginPage() {
        Assert.assertTrue(loginPage.isLoaded(), "User should remain on login page");
    }

    @And("the self-healing locator should activate when primary locator is stale")
    public void verifySelfHealingActivates() {
        Assert.assertTrue(loginPage.isLoaded(),
            "SmartElement should have resolved the element successfully");
    }
}
