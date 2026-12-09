package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.ExchangePage;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.Evidence;
import utilities.Strings;

public class ExchangeEligibilityTest extends BaseTest {
    @Test(description = "Read live exchange eligibility without confirming an exchange")
    public void exchangeEligibilityIsCaptured() {
        Evidence.id("TC-EX-01");
        Evidence.expected("A phone product exposes an exchange section. After a valid PIN, the page shows either an estimated exchange value or an unavailability message. No exchange is confirmed.");
        ProductPage product = openPhone();
        String before = new ExchangePage(driver()).section();
        ProductPage.PincodeResult pin = product.applyPincode("560103");
        String after = new ExchangePage(driver()).section();
        String combined = before + " " + after;
        Evidence.actual("PIN: " + pin.message + " | Exchange before: " + Strings.clip(before, 250)
                + " | Exchange after: " + Strings.clip(after, 250));
        Assert.assertFalse(combined.isBlank(), "Exchange section was not found on " + driver().getCurrentUrl());
        String lower = combined.toLowerCase();
        Assert.assertTrue(lower.contains("exchange"), combined);
        Assert.assertTrue(lower.contains("not available") || lower.contains("up to") || lower.contains("₹")
                || lower.contains("exchange offer"), "Exchange eligibility text was not specific: " + combined);
        Assert.assertFalse(product.paymentFieldsVisible(), "Payment fields appeared during exchange eligibility checks");
    }

    @Test(enabled = false, description = "Select an offered old device and stop before confirmation")
    public void selectOfferedDeviceWithoutConfirming() {
        Evidence.id("TC-EX-02");
        Evidence.expected("If Flipkart offers brand and model choices, the first real option shown is selected and any estimated value is recorded. Confirm, apply, and payment controls are not used. If the selector is absent, the unavailable state is recorded.");
        ProductPage product = openPhone();
        product.applyPincode("560103");
        String observation = new ExchangePage(driver()).selectOfferedDeviceWithoutConfirming();
        Evidence.actual(observation);
        Assert.assertFalse(observation.isBlank());
        Assert.assertFalse(product.paymentFieldsVisible(), "Payment fields were visible. No payment data was entered. " + observation);
        Assert.assertFalse(driver().getCurrentUrl().toLowerCase().contains("checkout"),
                "Exchange selection entered checkout. URL: " + driver().getCurrentUrl());
    }

    private ProductPage openPhone() {
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        var products = new SearchResultsPage(driver()).listings(3);
        Assert.assertFalse(products.isEmpty(), "No phone result was available for exchange checks");
        ProductPage product = new ProductPage(driver());
        product.open(products.get(0).url);
        return product;
    }
}
