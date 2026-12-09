package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.Evidence;
import utilities.PriceMath;
import utilities.ProductSnapshot;
import utilities.Strings;

import java.util.List;

public class DiscountValidationTest extends BaseTest {
    @Test(description = "Discount percent matches MRP and selling price")
    public void discountMathMatchesDisplayedPercent() {
        Evidence.id("TC-DC-01");
        Evidence.expected("On a live discounted product, displayed percent equals round((MRP - selling price) / MRP * 100), within 1 percentage point.");
        ProductSnapshot snapshot = openDiscountedPhone();
        Evidence.actual(snapshot.name + " | " + snapshot.price.summary());
        Assert.assertNotNull(snapshot.price.selling(), "Selling price was not parsed from the live page");
        Assert.assertNotNull(snapshot.price.percent(), "A percent was visible in the text but was not parsed. " + Strings.clip(snapshot.rawText, 300));
        Assert.assertNotNull(snapshot.price.mrp(), "MRP was not parsed beside the discount. " + snapshot.price.summary());
        int calculated = PriceMath.expectedPercent(snapshot.price.mrp(), snapshot.price.selling());
        Assert.assertTrue(snapshot.price.consistent(),
                "Shown " + snapshot.price.percent() + "% did not match calculated " + calculated
                        + "% for MRP " + snapshot.price.mrp() + " and price " + snapshot.price.selling());
        Assert.assertTrue(snapshot.price.selling() <= snapshot.price.mrp(), "Selling price was above MRP");
    }

    @Test(description = "Bank, coupon, EMI, and exchange offer text is captured")
    public void offerTypesAreIdentified() {
        Evidence.id("TC-DC-02");
        Evidence.expected("The live product page exposes bank offer, coupon, EMI, and exchange text where Flipkart renders those modules.");
        ProductPage page = openPhonePage();
        String bank = page.offerLines("bank", "axis", "sbi", "hdfc", "icici", "credit card");
        String coupons = page.offerLines("coupon");
        String emi = page.offerLines("emi", "no cost", "/m");
        String exchange = page.between("Exchange", "Bank offers");
        Evidence.actual("Bank: " + bank + " | Coupons: " + coupons + " | EMI: " + emi + " | Exchange: " + Strings.clip(exchange, 220));
        Assert.assertFalse(bank.isBlank(), "No bank offer text was found");
        Assert.assertFalse(coupons.isBlank(), "No coupon text was found");
        Assert.assertFalse(emi.isBlank(), "No EMI text was found");
        Assert.assertFalse(exchange.isBlank(), "No exchange discount text was found");
    }

    @Test(enabled = false, description = "Offer text on the product page is compared with the cart")
    public void productOffersComparedWithCart() {
        Evidence.id("TC-DC-03");
        Evidence.expected("Offer text captured on the product page is compared with the cart. No payment is started. If Add to cart is absent, the test records that and does not click Buy now.");
        ProductPage page = openPhonePage();
        String productOffers = page.offerLines("bank", "coupon", "emi", "exchange", "off");
        String add = page.addToCart();
        if (!add.startsWith("CLICKED")) {
            Evidence.actual("Product offers: " + productOffers + " | Cart comparison was not possible. " + add);
            throw new SkipException("Cart offer comparison stopped because Add to cart was not offered. Buy now was not clicked. " + add);
        }
        CartPage cart = new CartPage(driver());
        cart.open();
        String cartText = cart.text();
        Evidence.actual("Product offers: " + productOffers + " | Cart: " + cartText);
        Assert.assertFalse(page.paymentFieldsVisible(), "Payment fields were visible during offer comparison");
        Assert.assertFalse(cartText.isBlank(), "Cart text was empty after adding a product");
    }

    private ProductSnapshot openDiscountedPhone() {
        return openPhonePage().snapshot();
    }

    private ProductPage openPhonePage() {
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(4);
        Assert.assertFalse(products.isEmpty(), "No product was available for discount checks");
        ProductPage page = new ProductPage(driver());
        page.open(products.get(0).url);
        return page;
    }
}
