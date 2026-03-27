package com.qa.pages.cart;

import com.qa.core.wait.WaitManager;
import com.qa.pages.BasePage;
import com.qa.pages.checkout.CheckoutPage;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;

import java.util.List;

@Log4j2
public class CartPage extends BasePage {

    private final By CART_TITLE      = By.cssSelector(".title");
    private final By CART_ITEMS      = By.cssSelector(".cart_item");
    private final By ITEM_NAMES      = By.cssSelector(".inventory_item_name");
    private final By CHECKOUT_BUTTON = By.cssSelector("[data-test='checkout']");
    private final By CONTINUE_BUTTON = By.cssSelector("[data-test='continue-shopping']");

    @Step("Verify Cart page is loaded")
    public boolean isLoaded() {
        waitForUrl("cart");
        return getText(CART_TITLE).equalsIgnoreCase("Your Cart");
    }

    @Step("Get cart item count")
    public int getItemCount() {
        try {
            WaitManager.waitForUrlContains("cart");
            // Wait for cart page to fully load — title must be visible first
            WaitManager.waitForVisible(CART_TITLE);
            // If there are items, wait for them — otherwise return 0
            return WaitManager.waitForAllVisible(CART_ITEMS).size();
        } catch (Exception e) {
            return 0;
        }
    }

    @Step("Get all item names in cart")
    public List<String> getItemNames() {
        return getAllTexts(ITEM_NAMES);
    }

    @Step("Verify cart contains '{itemName}'")
    public boolean containsItem(String itemName) {
        return getItemNames().stream().anyMatch(n -> n.equalsIgnoreCase(itemName));
    }

    @Step("Proceed to checkout")
    public CheckoutPage proceedToCheckout() {
        click(CHECKOUT_BUTTON);
        return new CheckoutPage();
    }

    @Step("Continue shopping")
    public void continueShopping() {
        click(CONTINUE_BUTTON);
    }
}
