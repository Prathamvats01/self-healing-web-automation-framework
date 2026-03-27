package com.qa.pages.product;

import com.qa.core.wait.WaitManager;
import com.qa.pages.BasePage;
import com.qa.pages.cart.CartPage;
import io.qameta.allure.Step;
import lombok.extern.log4j.Log4j2;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Log4j2
public class ProductsPage extends BasePage {

    private final By PAGE_TITLE    = By.cssSelector(".title");
    private final By PRODUCT_ITEMS = By.cssSelector(".inventory_item");
    private final By PRODUCT_NAMES = By.cssSelector(".inventory_item_name");
    private final By PRODUCT_PRICES= By.cssSelector(".inventory_item_price");
    private final By SORT_DROPDOWN = By.cssSelector("[data-test='product_sort_container']");
    private final By SHOPPING_CART = By.cssSelector(".shopping_cart_link");
    private final By CART_BADGE    = By.cssSelector(".shopping_cart_badge");
    private final By BURGER_MENU   = By.id("react-burger-menu-btn");
    private final By LOGOUT_LINK   = By.id("logout_sidebar_link");

    @Step("Verify Products page is loaded")
    public boolean isLoaded() {
        waitForUrl("inventory");
        return getText(PAGE_TITLE).equalsIgnoreCase("Products");
    }

    @Step("Get product count")
    public int getProductCount() {
        return WaitManager.waitForAllVisible(PRODUCT_ITEMS).size();
    }

    @Step("Get all product names")
    public List<String> getAllProductNames() {
        return getAllTexts(PRODUCT_NAMES);
    }

    @Step("Get all product prices")
    public List<Double> getAllProductPrices() {
        return getAllTexts(PRODUCT_PRICES).stream()
            .map(p -> Double.parseDouble(p.replace("$", "").trim()))
            .collect(Collectors.toList());
    }

    /**
     * Adds a product to cart by name.
     * Finds the matching inventory_item, then clicks the Add to Cart button
     * SCOPED to that item — avoids SmartElement document-level XPath issues.
     */
    @Step("Add '{productName}' to cart")
    public ProductsPage addToCartByName(String productName) {
        List<WebElement> items = WaitManager.waitForAllVisible(PRODUCT_ITEMS);
        for (WebElement item : items) {
            String itemName = item.findElement(By.cssSelector(".inventory_item_name")).getText();
            if (itemName.equalsIgnoreCase(productName)) {
                String dataTestId = "add-to-cart-" + productName.toLowerCase().replace(" ", "-");
                WebElement addBtn;
                try {
                    addBtn = item.findElement(By.cssSelector("[data-test='" + dataTestId + "']"));
                } catch (NoSuchElementException e) {
                    addBtn = item.findElement(By.cssSelector("button.btn_inventory"));
                }
                addBtn.click();
                // Wait for the button to change to "Remove" — confirms item was added
                try {
                    String removeTestId = "remove-" + productName.toLowerCase().replace(" ", "-");
                    WaitManager.waitForVisible(
                        By.cssSelector("[data-test='" + removeTestId + "']"),
                        WaitManager.SHORT_TIMEOUT
                    );
                } catch (Exception e) {
                    // Fallback: wait briefly for DOM to settle
                    try { Thread.sleep(500); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
                log.info("Added to cart: {}", productName);
                return this;
            }
        }
        throw new RuntimeException("Product not found on page: " + productName);
    }

    @Step("Sort products by: {sortOption}")
    public ProductsPage sortBy(String sortOption) {
        selectByVisibleText(SORT_DROPDOWN, sortOption);
        return this;
    }

    @Step("Get cart badge count")
    public int getCartCount() {
        try {
            // Wait up to 5s for badge to appear
            WaitManager.waitForVisible(CART_BADGE, WaitManager.SHORT_TIMEOUT);
            return Integer.parseInt(getText(CART_BADGE));
        } catch (Exception e) {
            return 0;
        }
    }

    @Step("Open shopping cart")
    public CartPage openCart() {
        click(SHOPPING_CART);
        return new CartPage();
    }

    @Step("Verify sorted by name A-Z")
    public boolean isSortedByNameAscending() {
        List<String> names  = getAllProductNames();
        List<String> sorted = names.stream().sorted().collect(Collectors.toList());
        return names.equals(sorted);
    }

    @Step("Verify sorted by price low-high")
    public boolean isSortedByPriceLowToHigh() {
        List<Double> prices = getAllProductPrices();
        List<Double> sorted = prices.stream().sorted(Comparator.naturalOrder()).collect(Collectors.toList());
        return prices.equals(sorted);
    }

    @Step("Logout")
    public void logout() {
        click(BURGER_MENU);
        WaitManager.waitForClickable(LOGOUT_LINK).click();
    }
}
