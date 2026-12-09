package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.CheckoutPage;
import pages.ComparisonPage;
import pages.ExchangePage;
import pages.HomePage;
import pages.OrdersPage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.ComparisonReporter;
import utilities.ConfigReader;
import utilities.Evidence;
import utilities.PriceMath;
import utilities.ProductSnapshot;
import utilities.Strings;

import java.util.List;

public class RegressionTest extends BaseTest {
    private String productUrl = "";

    @BeforeClass(alwaysRun = true)
    public void rememberALiveProduct() {
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(2);
        Assert.assertFalse(products.isEmpty(), "Regression fixture could not find a live product");
        productUrl = products.get(0).url;
    }

    @Test(description = "Regression: homepage")
    public void homepageLoads() {
        Evidence.id("TC-RG-01");
        Evidence.expected("Homepage loads on the live site with a visible search box.");
        HomePage home = new HomePage(driver());
        home.openHome();
        Evidence.actual("Title: " + driver().getTitle() + " | Search visible: " + home.searchBoxVisible());
        Assert.assertTrue(driver().getTitle().toLowerCase().contains("flipkart") || driver().getTitle().toLowerCase().contains("online shopping"));
        Assert.assertTrue(home.searchBoxVisible());
    }

    @Test(description = "Regression: product search")
    public void productSearch() {
        Evidence.id("TC-RG-02");
        Evidence.expected("Searching Apple iPhone returns live results that mention iPhone.");
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Apple iPhone");
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(5);
        Evidence.actual("Count: " + products.size() + " | First: " + (products.isEmpty() ? "none" : products.get(0).name));
        Assert.assertFalse(products.isEmpty());
        Assert.assertTrue(products.stream().anyMatch(item -> item.rawText.toLowerCase().contains("iphone") || item.name.toLowerCase().contains("iphone")));
    }

    @Test(enabled = false, description = "Regression: search result fields")
    public void searchResultFields() {
        Evidence.id("TC-RG-03");
        Evidence.expected("A Samsung Galaxy result card or link exposes a name and a rupee price.");
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(3);
        ProductSnapshot first = products.get(0);
        Evidence.actual(first.name + " | " + first.price.summary());
        Assert.assertFalse(first.name.isBlank());
        Assert.assertTrue(first.rawText.contains("₹") || first.price.selling() != null);
    }

    @Test(description = "Regression: product details")
    public void productDetails() {
        Evidence.id("TC-RG-04");
        Evidence.expected("The fixture product page shows a name, rating, and highlight or specification text.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        ProductSnapshot snapshot = page.snapshot();
        Evidence.actual(snapshot.name + " | Rating: " + snapshot.rating + " | Highlights: " + Strings.clip(page.highlights(), 180));
        Assert.assertFalse(snapshot.name.isBlank());
        Assert.assertFalse(snapshot.rating.isBlank(), "Rating missing");
        Assert.assertTrue(page.highlights().length() > 10 || !snapshot.ram.isBlank());
    }

    @Test(enabled = false, description = "Regression: availability")
    public void availability() {
        Evidence.id("TC-RG-05");
        Evidence.expected("PIN 560103 is applied on the fixture product and the delivery section is captured.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        ProductPage.PincodeResult result = page.applyPincode("560103");
        Evidence.actual(result.message);
        Assert.assertTrue(result.suggestionSelected, result.message);
    }

    @Test(enabled = false, description = "Regression: price math")
    public void priceValidation() {
        Evidence.id("TC-RG-06");
        Evidence.expected("The fixture product's displayed discount matches the MRP and selling price within 1 point when all three are shown.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        ProductSnapshot snapshot = page.snapshot();
        Evidence.actual(snapshot.price.summary());
        Assert.assertNotNull(snapshot.price.selling());
        if (snapshot.price.percent() != null && snapshot.price.mrp() != null) {
            Assert.assertTrue(snapshot.price.consistent(),
                    "Calculated " + PriceMath.expectedPercent(snapshot.price.mrp(), snapshot.price.selling()));
        }
    }

    @Test(enabled = false, description = "Regression: comparison report")
    public void comparison() {
        Evidence.id("TC-RG-07");
        Evidence.expected("Two Samsung Galaxy products produce a comparison report with at least one difference. Native compare is used only when Flipkart shows it.");
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        List<ProductSnapshot> listed = new SearchResultsPage(driver()).listings(4).stream()
                .filter(item -> item.url.contains("/p/")).toList();
        Assert.assertTrue(listed.size() >= 2, "Not enough products to compare");
        ProductPage page = new ProductPage(driver());
        page.open(listed.get(0).url);
        ProductSnapshot left = page.snapshot();
        page.open(listed.get(1).url);
        ProductSnapshot right = page.snapshot();
        String nativeText = "";
        home.openHome();
        home.search("Samsung Galaxy");
        SearchResultsPage results = new SearchResultsPage(driver());
        if (results.compareControlsPresent() && results.selectForCompare(2) >= 2 && results.openCompareTray()) {
            nativeText = new ComparisonPage(driver()).readComparison();
        }
        String report = ComparisonReporter.write("TC-RG-07", left, right, nativeText);
        List<String> diffs = left.differencesAgainst(right);
        Evidence.actual(left.name + " vs " + right.name + " | " + diffs + " | " + report);
        Assert.assertFalse(diffs.isEmpty());
    }

    @Test(enabled = false, description = "Regression: exchange eligibility")
    public void exchange() {
        Evidence.id("TC-RG-08");
        Evidence.expected("The fixture phone shows exchange eligibility text. No exchange is confirmed.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        page.applyPincode("560103");
        String section = new ExchangePage(driver()).section();
        Evidence.actual(Strings.clip(section, 300));
        Assert.assertTrue(section.toLowerCase().contains("exchange"), section);
        Assert.assertFalse(page.paymentFieldsVisible());
    }

    @Test(enabled = false, description = "Regression: discount text")
    public void discount() {
        Evidence.id("TC-RG-09");
        Evidence.expected("The fixture product shows a rupee price and, when a percent is displayed, the math matches.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        ProductSnapshot snapshot = page.snapshot();
        Evidence.actual(snapshot.name + " | " + snapshot.price.summary() + " | Bank: " + page.offerLines("bank", "coupon", "emi"));
        Assert.assertTrue(snapshot.rawText.contains("₹"));
        if (snapshot.price.percent() != null && snapshot.price.mrp() != null) {
            Assert.assertTrue(snapshot.price.consistent());
        }
    }

    @Test(description = "Regression: cart add")
    public void cart() {
        Evidence.id("TC-RG-10");
        Evidence.expected("If the fixture product offers Add to cart, the cart contains it. Buy now is not clicked.");
        String added = addToCartFromLiveCatalog();
        if (!added.startsWith("CLICKED") && !added.startsWith("ALREADY_IN_CART")) {
            Evidence.actual(added);
            throw new SkipException("Add to cart was not offered on the live products checked. Buy now was not clicked. " + added);
        }
        CartPage cart = new CartPage(driver());
        cart.open();
        Evidence.actual(cart.text());
        Assert.assertTrue(cart.text().contains("₹"), cart.text());
    }

    @Test(description = "Regression: checkout stops before payment")
    public void checkout() {
        Evidence.id("TC-RG-11");
        Evidence.expected("From the cart, checkout navigation stops at login or before payment. No order is placed.");
        String added = addToCartFromLiveCatalog();
        if (!added.startsWith("CLICKED") && !added.startsWith("ALREADY_IN_CART")) {
            Evidence.actual(added);
            throw new SkipException("Checkout regression stopped because Add to cart was not offered. " + added);
        }
        new CartPage(driver()).open();
        String journey = new CheckoutPage(driver()).advanceWithoutPayment();
        Evidence.actual(journey);
        Assert.assertFalse(journey.toLowerCase().contains("order placed"));
        Assert.assertFalse(journey.toLowerCase().contains("cvv entered"));
    }

    private String addToCartFromLiveCatalog() {
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        String added = page.addToCart();
        if (added.startsWith("CLICKED") || added.startsWith("ALREADY_IN_CART")) {
            return added;
        }
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Wireless Headphones");
        for (ProductSnapshot product : new SearchResultsPage(driver()).listings(1)) {
            if (!product.url.contains("/p/")) {
                continue;
            }
            page.open(product.url);
            added = page.addToCart();
            if (added.startsWith("CLICKED") || added.startsWith("ALREADY_IN_CART")) {
                return added;
            }
        }
        return added;
    }

    @Test(enabled = false, description = "Regression: order tracking gate")
    public void orders() {
        Evidence.id("TC-RG-12");
        Evidence.expected("My Orders is opened. Without an authorized session the login wall is recorded and OTP is not bypassed. No order is placed.");
        OrdersPage orders = new OrdersPage(driver());
        String text = orders.open();
        Evidence.actual("URL: " + driver().getCurrentUrl() + " | " + Strings.clip(text, 300));
        if (orders.loginWall() || driver().getCurrentUrl().toLowerCase().contains("login")) {
            throw new SkipException("Orders require login. session.cookie blank=" + ConfigReader.get("session.cookie").isBlank()
                    + ". OTP was not bypassed.");
        }
        Assert.assertTrue(text.toLowerCase().contains("order"));
    }
}
