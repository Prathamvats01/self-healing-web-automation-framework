package com.qa.stepdefs;

import com.qa.pages.cart.CartPage;
import com.qa.pages.checkout.CheckoutPage;
import com.qa.pages.product.ProductsPage;
import com.qa.utils.config.ConfigManager;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.log4j.Log4j2;
import org.testng.Assert;

import java.util.List;

@Log4j2
public class ProductStepDefs {

    private ProductsPage productsPage;
    private CartPage     cartPage;
    private CheckoutPage checkoutPage;

    // ── Given ─────────────────────────────────────────────────────

    @Given("the user is logged in and on the products page")
    public void userIsOnProductsPage() {
        ConfigManager cfg = ConfigManager.getInstance();
        productsPage = new com.qa.pages.login.LoginPage()
            .loginAs(cfg.username(), cfg.password());
        Assert.assertTrue(productsPage.isLoaded(), "Should be on products page after login");
    }

    // ── Product steps ─────────────────────────────────────────────

    @Then("the products page should display {int} products")
    public void verifyProductCount(int expected) {
        Assert.assertEquals(productsPage.getProductCount(), expected,
            "Product count should be " + expected);
    }

    @When("the user sorts products by {string}")
    public void sortProductsBy(String sortOption) {
        productsPage.sortBy(sortOption);
    }

    @Then("the products should be sorted by name ascending")
    public void verifyNameAscendingSort() {
        Assert.assertTrue(productsPage.isSortedByNameAscending(),
            "Products should be sorted A→Z");
    }

    @Then("the products should be sorted by price low to high")
    public void verifyPriceLowToHighSort() {
        Assert.assertTrue(productsPage.isSortedByPriceLowToHigh(),
            "Products should be sorted price low→high");
    }

    @When("the user adds {string} to the cart")
    public void addProductToCart(String productName) {
        productsPage.addToCartByName(productName);
    }

    @And("the user adds the following products to the cart")
    public void addMultipleProductsToCart(List<String> productNames) {
        productNames.forEach(productsPage::addToCartByName);
    }

    // NOTE: Step text uses "items" (no parentheses) — matches feature files exactly
    @Then("the cart badge should show {int} items")
    public void verifyCartBadgeCount(int expected) {
        Assert.assertEquals(productsPage.getCartCount(), expected,
            "Cart badge count should be " + expected);
    }

    @When("the user opens the shopping cart")
    public void openShoppingCart() {
        cartPage = productsPage.openCart();
    }

    // ── Cart steps ────────────────────────────────────────────────

    // NOTE: "items" not "item(s)" — avoids Cucumber regex capture group issue
    @Then("the cart should contain {int} items")
    public void verifyCartItemCount(int expected) {
        Assert.assertEquals(cartPage.getItemCount(), expected,
            "Cart should contain " + expected + " items");
    }

    @Then("the cart should contain {string}")
    public void verifyCartContainsItem(String itemName) {
        Assert.assertTrue(cartPage.containsItem(itemName),
            "Cart should contain: " + itemName);
    }

    @When("the user proceeds to checkout")
    public void proceedToCheckout() {
        checkoutPage = cartPage.proceedToCheckout();
    }

    // ── Checkout steps ────────────────────────────────────────────

    @Then("the checkout step 1 page should be displayed")
    public void verifyCheckoutStep1() {
        Assert.assertTrue(checkoutPage.isStep1Loaded(), "Checkout Step 1 should be loaded");
    }

    @When("the user fills in checkout info with first name {string} last name {string} postal code {string}")
    public void fillCheckoutInfo(String firstName, String lastName, String postalCode) {
        checkoutPage.fillCustomerInfo(firstName, lastName, postalCode).clickContinue();
    }

    @Then("the checkout overview page should be displayed")
    public void verifyCheckoutStep2() {
        Assert.assertTrue(checkoutPage.isStep2Loaded(), "Checkout Overview should be loaded");
    }

    @When("the user completes the order")
    public void completeOrder() {
        checkoutPage.clickFinish();
    }

    @Then("the order confirmation page should be displayed")
    public void verifyOrderComplete() {
        Assert.assertTrue(checkoutPage.isOrderComplete(), "Order confirmation should be displayed");
        Assert.assertEquals(checkoutPage.getConfirmationHeader(),
            "Thank you for your order!", "Confirmation header should match");
    }

    @Then("the checkout error should contain {string}")
    public void verifyCheckoutError(String expectedError) {
        Assert.assertTrue(checkoutPage.isErrorDisplayed(), "Checkout error should be displayed");
        Assert.assertTrue(checkoutPage.getErrorMessage().contains(expectedError),
            "Error should contain: " + expectedError);
    }
}
