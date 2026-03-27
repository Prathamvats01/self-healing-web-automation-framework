package com.qa.pages.checkout;

import com.qa.pages.BasePage;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;

@Log4j2
public class CheckoutPage extends BasePage {

    private final By FIRST_NAME    = By.cssSelector("[data-test='firstName']");
    private final By LAST_NAME     = By.cssSelector("[data-test='lastName']");
    private final By POSTAL_CODE   = By.cssSelector("[data-test='postalCode']");
    private final By CONTINUE_BTN  = By.cssSelector("[data-test='continue']");
    private final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");
    private final By SUMMARY_TITLE = By.cssSelector(".title");
    private final By FINISH_BTN    = By.cssSelector("[data-test='finish']");
    private final By COMPLETE_HDR  = By.cssSelector(".complete-header");
    private final By BACK_HOME_BTN = By.cssSelector("[data-test='back-to-products']");

    @Step("Verify Checkout Step 1 loaded")
    public boolean isStep1Loaded() {
        waitForUrl("checkout-step-one");
        return isVisible(FIRST_NAME);
    }

    @Step("Fill customer info")
    public CheckoutPage fillCustomerInfo(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME,  firstName);
        type(LAST_NAME,   lastName);
        type(POSTAL_CODE, postalCode);
        return this;
    }

    @Step("Click Continue")
    public CheckoutPage clickContinue() {
        click(CONTINUE_BTN);
        return this;
    }

    public String getErrorMessage() { return getText(ERROR_MESSAGE); }
    public boolean isErrorDisplayed() { return isVisible(ERROR_MESSAGE); }

    @Step("Verify Checkout Overview loaded")
    public boolean isStep2Loaded() {
        waitForUrl("checkout-step-two");
        return getText(SUMMARY_TITLE).equalsIgnoreCase("Checkout: Overview");
    }

    @Step("Click Finish")
    public CheckoutPage clickFinish() {
        click(FINISH_BTN);
        return this;
    }

    @Step("Verify order complete")
    public boolean isOrderComplete() {
        waitForUrl("checkout-complete");
        return getText(COMPLETE_HDR).equalsIgnoreCase("Thank you for your order!");
    }

    public String getConfirmationHeader() { return getText(COMPLETE_HDR); }

    public void backToProducts() { click(BACK_HOME_BTN); }
}
