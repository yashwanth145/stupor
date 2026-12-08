package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.Evidence;
import utilities.ProductSnapshot;

import java.util.List;

public class CheckoutNavigationTest extends BaseTest {
    @Test(description = "Open checkout from the cart and stop before payment")
    public void checkoutStopsBeforePayment() {
        Evidence.id("TC-CO-01");
        Evidence.expected("Checkout is opened from the cart. Order summary, quantities, and delivery text are read when shown. The run stops at login, OTP, or payment fields. No card, UPI, CVV, or banking data is entered and no order is placed.");
        String addResult = addOneProduct();
        if (!addResult.startsWith("CLICKED") && !addResult.startsWith("ALREADY_IN_CART")) {
            Evidence.actual(addResult);
            throw new SkipException("Checkout was not opened because Add to cart was not offered. Buy now was not clicked, because that path leads toward purchase. " + addResult);
        }
        CartPage cart = new CartPage(driver());
        cart.open();
        String cartText = cart.text();
        if (cart.loginRequired() && cart.empty()) {
            Evidence.actual("Cart required login before checkout. " + cartText);
            throw new SkipException("Flipkart asked for login before the cart could be checked out. OTP was not bypassed. " + cartText);
        }
        String journey = new CheckoutPage(driver()).advanceWithoutPayment();
        boolean payment = new CheckoutPage(driver()).paymentFieldsVisible();
        Evidence.actual("Cart: " + cartText + " | Journey: " + journey + " | Payment fields visible at stop: " + payment);
        Assert.assertFalse(journey.toLowerCase().contains("order placed") || journey.toLowerCase().contains("order confirmed"),
                "An order appears to have been placed. " + journey);
        if (payment) {
            Assert.assertTrue(journey.toLowerCase().contains("no payment data"), journey);
        }
        Assert.assertTrue(cartText.length() > 40, "Cart page did not render text. URL: " + driver().getCurrentUrl() + " Journey: " + journey);
        Assert.assertTrue(journey.toLowerCase().contains("login")
                        || journey.toLowerCase().contains("otp")
                        || journey.toLowerCase().contains("payment")
                        || journey.toLowerCase().contains("deliver")
                        || journey.toLowerCase().contains("clicked place order")
                        || cartText.toLowerCase().contains("place order")
                        || cartText.toLowerCase().contains("login"),
                "Checkout did not show a cart summary, login wall, or payment boundary. " + journey + " Cart: " + cartText);
    }

    private String addOneProduct() {
        String last = "NOT_OFFERED. No search results.";
        for (String query : new String[] {"Wireless Headphones", "Casual Shoes", "Water Bottle"}) {
            HomePage home = new HomePage(driver());
            home.openHome();
            home.search(query);
            List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(3);
            ProductPage page = new ProductPage(driver());
            for (ProductSnapshot product : products) {
                if (!product.url.contains("/p/")) {
                    continue;
                }
                page.open(product.url);
                last = page.addToCart();
                if (last.startsWith("CLICKED") || last.startsWith("ALREADY_IN_CART")) {
                    return last;
                }
            }
        }
        return last;
    }
}
