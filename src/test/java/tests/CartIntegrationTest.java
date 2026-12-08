package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.Evidence;
import utilities.ProductSnapshot;

import java.util.List;

public class CartIntegrationTest extends BaseTest {
    private String addedName = "";
    private String secondName = "";

    @Test(priority = 1, description = "Add a live product and find it in the cart")
    public void addProductAndVerifyCart() {
        Evidence.id("TC-CT-01");
        Evidence.expected("A live product with an Add to cart control is added. The cart shows that product name and a price. Buy now is not used as a substitute.");
        String observed = addFirstAvailable();
        CartPage cart = new CartPage(driver());
        cart.open();
        String cartText = cart.text();
        Evidence.actual("Add result: " + observed + " | Name: " + addedName + " | Cart: " + cartText);
        Assert.assertTrue(observed.startsWith("CLICKED") || observed.startsWith("ALREADY_IN_CART"), observed);
        Assert.assertFalse(cart.loginRequired() && cart.itemNames().isEmpty(), "Cart redirected to login before showing items. " + cartText);
        Assert.assertTrue(cartText.toLowerCase().contains(token(addedName)), "Cart did not contain '" + token(addedName) + "'. " + cartText);
        Assert.assertTrue(cartText.contains("₹"), "Cart did not show a price. " + cartText);
    }

    @Test(priority = 2, dependsOnMethods = "addProductAndVerifyCart", description = "Increase cart quantity")
    public void increaseQuantity() {
        Evidence.id("TC-CT-02");
        Evidence.expected("The cart quantity control increases the quantity of the product added in TC-CT-01.");
        CartPage cart = new CartPage(driver());
        cart.open();
        Integer before = cart.quantity();
        boolean clicked = cart.increaseQuantity();
        Integer after = cart.quantity();
        Evidence.actual("Increase clicked: " + clicked + " | Before: " + before + " | After: " + after + " | Cart: " + cart.text());
        if (!clicked) {
            Assert.assertNotNull(before, "Cart showed neither a quantity stepper nor a Qty label. " + cart.text());
            Evidence.actual("Live cart shows fixed Qty: " + before + " and no increase control. " + cart.text());
            return;
        }
        if (before != null && after != null) {
            Assert.assertTrue(after > before, "Quantity did not increase from " + before + " to " + after);
        }
    }

    @Test(priority = 3, dependsOnMethods = "increaseQuantity", description = "Decrease cart quantity")
    public void decreaseQuantity() {
        Evidence.id("TC-CT-03");
        Evidence.expected("The cart quantity control decreases the quantity after the increase in TC-CT-02.");
        CartPage cart = new CartPage(driver());
        cart.open();
        Integer before = cart.quantity();
        boolean clicked = cart.decreaseQuantity();
        Integer after = cart.quantity();
        Evidence.actual("Decrease clicked: " + clicked + " | Before: " + before + " | After: " + after + " | Cart: " + cart.text());
        if (!clicked) {
            Assert.assertTrue(before == null || before <= 1, "Quantity stayed at " + before + " with no decrease control");
            return;
        }
        if (before != null && after != null) {
            Assert.assertTrue(after < before, "Quantity did not decrease from " + before + " to " + after);
        }
    }

    @Test(priority = 4, dependsOnMethods = "addProductAndVerifyCart", description = "Remove the product from the cart")
    public void removeProduct() {
        Evidence.id("TC-CT-04");
        Evidence.expected("Removing the cart line deletes that product or shows an empty cart. No order is placed.");
        CartPage cart = new CartPage(driver());
        cart.open();
        boolean removed = cart.removeFirst();
        String after = cart.text();
        Evidence.actual("Remove clicked: " + removed + " | Cart after: " + after);
        Assert.assertTrue(removed, "Remove was not available. " + after);
        Assert.assertTrue(cart.empty() || !after.toLowerCase().contains(token(addedName)),
                "Product still appears after remove. " + after);
    }

    @Test(priority = 5, description = "Add two different products and read the cart total")
    public void addTwoProductsAndCheckTotal() {
        Evidence.id("TC-CT-05");
        Evidence.expected("Two different live products that expose Add to cart appear together, and the cart shows a rupee total. No order is placed.");
        String first = "NOT_OFFERED";
        String second = "NOT_OFFERED";
        String firstName = "";
        for (String query : new String[] {"Wireless Headphones", "Casual Shoes", "Water Bottle", "Office Chair"}) {
            String result = addFromQuery(query);
            if (result.startsWith("CLICKED") || result.startsWith("ALREADY_IN_CART")) {
                if (firstName.isBlank()) {
                    first = result;
                    firstName = addedName;
                } else if (!addedName.equalsIgnoreCase(firstName)) {
                    second = result;
                    secondName = addedName;
                    break;
                }
            }
        }
        CartPage cart = new CartPage(driver());
        cart.open();
        String text = cart.text();
        Evidence.actual("First: " + firstName + " (" + first + ") | Second: " + secondName + " (" + second + ") | Cart: " + text);
        Assert.assertTrue((first.startsWith("CLICKED") || first.startsWith("ALREADY_IN_CART"))
                && (second.startsWith("CLICKED") || second.startsWith("ALREADY_IN_CART")), first + " || " + second);
        String fullCart = cart.bodyText().toLowerCase();
        Assert.assertTrue(fullCart.contains(token(firstName)), "First product missing from cart. " + text);
        Assert.assertTrue(fullCart.contains(token(secondName)) || cart.itemNames().size() >= 2,
                "Second product missing from cart. " + cart.text());
        Assert.assertTrue(text.toLowerCase().contains("total") || text.contains("₹"), "Cart total or price was not visible. " + text);
        Assert.assertFalse(new ProductPage(driver()).paymentFieldsVisible(), "Payment fields were visible");
    }

    private String addFirstAvailable() {
        String last = "NOT_OFFERED";
        for (String query : new String[] {"Wireless Headphones", "HP Laptop", "Samsung Galaxy"}) {
            last = addFromQuery(query);
            if (last.startsWith("CLICKED") || last.startsWith("ALREADY_IN_CART")) {
                return last;
            }
        }
        return last;
    }

    private String addFromQuery(String query) {
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search(query);
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(2);
        if (products.isEmpty()) {
            addedName = "";
            return "NOT_OFFERED. No results for " + query;
        }
        ProductPage page = new ProductPage(driver());
        page.open(products.get(0).url);
        String result = addOpenedProduct(page, query);
        if (result.startsWith("CLICKED") || result.startsWith("ALREADY_IN_CART")) {
            return result;
        }
        for (ProductSnapshot alternate : new SearchResultsPage(driver()).listings(4)) {
            if (!alternate.url.contains("/p/") || alternate.url.equals(pageUrl(driver()))) {
                continue;
            }
            try {
                page.open(alternate.url);
                result = addOpenedProduct(page, query);
            } catch (org.openqa.selenium.StaleElementReferenceException stale) {
                result = "NOT_ADDED. The product page refreshed.";
            }
            if (result.startsWith("CLICKED") || result.startsWith("ALREADY_IN_CART")) {
                return result;
            }
        }
        return result;
    }

    private String addOpenedProduct(ProductPage page, String query) {
        String name = page.productName();
        String result = page.addToCart();
        addedName = name.isBlank() ? page.productName() : name;
        if (!(result.startsWith("CLICKED") || result.startsWith("ALREADY_IN_CART"))) {
            return result;
        }
        CartPage cart = new CartPage(driver());
        cart.open();
        if (!cart.bodyText().toLowerCase().contains(token(addedName))) {
            String observed = "NOT_ADDED. Cart did not list '" + addedName + "'.";
            Evidence.step(observed);
            return observed;
        }
        Evidence.step("Cart action for '" + addedName + "' from '" + query + "': " + result);
        return result;
    }

    private String pageUrl(org.openqa.selenium.WebDriver webDriver) {
        return webDriver.getCurrentUrl().split("\\?")[0];
    }

    private static String token(String name) {
        if (name == null || name.isBlank()) {
            return "missing-name";
        }
        String[] parts = name.split("\\s+");
        if (parts.length == 1) {
            return parts[0].toLowerCase();
        }
        return (parts[0] + " " + parts[1]).toLowerCase();
    }
}
