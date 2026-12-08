package tests;

import base.BaseTest;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.Evidence;

import java.util.List;

public class ProductAvailabilityTest extends BaseTest {
    private String productUrl = "";

    @BeforeClass(alwaysRun = true)
    public void openAProduct() {
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        List<utilities.ProductSnapshot> products = new SearchResultsPage(driver()).listings(3);
        Assert.assertFalse(products.isEmpty(), "No product was available to check delivery");
        productUrl = products.get(0).url;
    }

    @Test(dataProvider = "pincodes", dataProviderClass = DataProviders.class, description = "Delivery PIN behaviour on a live product")
    public void deliveryPin(String id, String pin, String kind) {
        Evidence.id(id);
        driver().manage().deleteAllCookies();
        ((JavascriptExecutor) driver()).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        if ("valid".equalsIgnoreCase(kind)) {
            Evidence.expected("PIN " + pin + " is accepted by the live location search, and the delivery section is captured, including any date Flipkart shows.");
        } else {
            Evidence.expected("PIN " + pin + " is not accepted as a delivery location. The page shows no matching suggestion or an invalid/unavailable message.");
        }
        ProductPage.PincodeResult result = page.applyPincode(pin);
        Evidence.actual(result.message + " | suggestionSelected=" + result.suggestionSelected);
        Assert.assertFalse(result.message.isBlank(), "No delivery observation was captured");
        if ("valid".equalsIgnoreCase(kind)) {
            Assert.assertTrue(result.suggestionSelected, "Valid PIN was not applied. " + result.message);
            Assert.assertTrue(result.message.toLowerCase().contains("delivery") || result.message.matches("(?i).*(today|tomorrow|mon|tue|wed|thu|fri|sat|sun|jan|feb|mar|apr|may|jun|jul|aug|sep|oct|nov|dec).*"),
                    "Delivery text was not captured. " + result.message);
        } else {
            Assert.assertFalse(result.suggestionSelected, "Invalid PIN produced a location suggestion. " + result.message);
        }
    }
}
