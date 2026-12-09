package tests;

import base.BaseTest;
import org.openqa.selenium.Dimension;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.Evidence;
import utilities.ProductSnapshot;
import utilities.Strings;

import java.util.List;

public class UsabilityTest extends BaseTest {
    private String productUrl = "";

    @BeforeClass(alwaysRun = true)
    public void openFixture() {
        driver().manage().window().setSize(new Dimension(1440, 1000));
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(1);
        Assert.assertFalse(products.isEmpty(), "Usability fixture found no product");
        productUrl = products.get(0).url;
    }

    @Test(description = "Homepage interface")
    public void homepageInterface() {
        Evidence.id("TC-US-01");
        Evidence.expected("The homepage shows the Flipkart title and a header search box inside the viewport.");
        HomePage home = new HomePage(driver());
        home.openHome();
        Evidence.actual("Title: " + driver().getTitle() + " | Search in viewport: " + home.searchInViewport());
        Assert.assertFalse(driver().getTitle().isBlank());
        Assert.assertTrue(home.searchBoxVisible());
        Assert.assertTrue(home.searchInViewport(), "Search box was outside the desktop viewport");
    }

    @Test(enabled = false, description = "Search bar visibility and readable type")
    public void searchBar() {
        Evidence.id("TC-US-02");
        Evidence.expected("The search box is displayed and its font size is at least 12px.");
        HomePage home = new HomePage(driver());
        home.openHome();
        String font = home.searchFontSize();
        Evidence.actual("Font size: " + font);
        Assert.assertTrue(home.searchBoxVisible());
        Assert.assertTrue(pixels(font) >= 12, font);
    }

    @Test(description = "Navigation labels")
    public void navigationMenu() {
        Evidence.id("TC-US-03");
        Evidence.expected("Cart is visible, and at least one of Mobiles or Electronics is visible in the header or category navigation.");
        HomePage home = new HomePage(driver());
        home.openHome();
        boolean cart = home.linkVisible("Cart");
        boolean mobiles = home.linkVisible("Mobiles");
        boolean electronics = home.linkVisible("Electronics");
        Evidence.actual("Cart: " + cart + " | Mobiles: " + mobiles + " | Electronics: " + electronics);
        Assert.assertTrue(cart, "Cart link was not visible");
        Assert.assertTrue(mobiles || electronics, "Neither Mobiles nor Electronics was visible");
    }

    @Test(description = "Product information is readable")
    public void productInformation() {
        Evidence.id("TC-US-04");
        Evidence.expected("The product page shows the product name and a rupee price without requiring payment.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        ProductSnapshot snapshot = page.snapshot();
        Evidence.actual(snapshot.name + " | " + snapshot.price.summary());
        Assert.assertTrue(snapshot.name.length() > 5, snapshot.name);
        Assert.assertTrue(snapshot.rawText.contains("₹"));
    }

    @Test(enabled = false, description = "Product image loads")
    public void productImageLoads() {
        Evidence.id("TC-US-05");
        Evidence.expected("At least one product image reports a natural width greater than 20 pixels.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        boolean loaded = page.imageLoaded();
        Evidence.actual("Image loaded: " + loaded + " | URL: " + driver().getCurrentUrl());
        Assert.assertTrue(loaded, "No loaded product image was found");
    }

    @Test(description = "Purchase action is visible")
    public void purchaseActionVisible() {
        Evidence.id("TC-US-06");
        Evidence.expected("The product page shows Add to cart, Buy now, or Notify me. The control is only checked for visibility.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        String action = page.purchaseAction();
        Evidence.actual("Visible action: " + action);
        Assert.assertFalse(action.isBlank(), "No purchase action was visible");
    }

    @Test(enabled = false, description = "Price and discount readability")
    public void priceAndDiscountReadable() {
        Evidence.id("TC-US-07");
        Evidence.expected("A rupee price is visible. When a percent is shown, that discount text is visible too. Price type is at least 12px when an element exposes it.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        ProductSnapshot snapshot = page.snapshot();
        String font = page.priceFontSize();
        Evidence.actual(snapshot.price.summary() + " | Price font: " + font);
        Assert.assertNotNull(snapshot.price.selling(), snapshot.price.summary());
        if (!font.isBlank()) {
            Assert.assertTrue(pixels(font) >= 12, font);
        }
        if (snapshot.rawText.contains("%")) {
            Assert.assertNotNull(snapshot.price.percent(), "Percent text was on the page but not associated with a price");
        }
    }

    @Test(enabled = false, description = "Delivery information is visible")
    public void deliveryInformation() {
        Evidence.id("TC-US-08");
        Evidence.expected("The product page shows a delivery section before a PIN is submitted.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        String delivery = page.deliveryBlock();
        Evidence.actual(delivery);
        Assert.assertTrue(delivery.toLowerCase().contains("deliver"), delivery);
    }

    @Test(enabled = false, description = "Invalid search feedback")
    public void invalidSearchFeedback() {
        Evidence.id("TC-US-09");
        Evidence.expected("An invalid query produces a no-results message or a results page that does not sell that exact nonsense string.");
        HomePage home = new HomePage(driver());
        home.openHome();
        String query = "zzqqxxnonexistentitem987654";
        home.search(query);
        SearchResultsPage results = new SearchResultsPage(driver());
        List<ProductSnapshot> products = results.listings(3);
        boolean exact = products.stream().anyMatch(item -> item.name.toLowerCase().contains(query));
        Evidence.actual("No-results message: " + results.noResultsMessage() + " | Sample: "
                + products.stream().map(item -> item.name).toList());
        Assert.assertFalse(exact);
        Assert.assertTrue(results.noResultsMessage() || !products.isEmpty() || driver().getCurrentUrl().contains("q="));
    }

    @Test(enabled = false, description = "Navigation returns home")
    public void navigationConsistency() {
        Evidence.id("TC-US-10");
        Evidence.expected("From a product page, the Home link returns to a page with the search box and without a product path.");
        ProductPage page = new ProductPage(driver());
        page.open(productUrl);
        HomePage home = new HomePage(driver());
        home.dismissOverlays();
        org.openqa.selenium.WebElement homeLink = null;
        for (org.openqa.selenium.WebElement candidate : driver().findElements(org.openqa.selenium.By.xpath(
                "//a[normalize-space(.)='Home' or @href='/' or @href='https://www.flipkart.com/']"))) {
            try {
                if (candidate.isDisplayed()) {
                    homeLink = candidate;
                    break;
                }
            } catch (RuntimeException ignored) {
                // Stale breadcrumb link.
            }
        }
        Assert.assertNotNull(homeLink, "Home link was not visible on the product page");
        String href = homeLink.getAttribute("href");
        homeLink.click();
        boolean leftProduct;
        try {
            leftProduct = Boolean.TRUE.equals(new org.openqa.selenium.support.ui.WebDriverWait(driver(), java.time.Duration.ofSeconds(8))
                    .until(d -> !d.getCurrentUrl().contains("/p/")));
        } catch (org.openqa.selenium.TimeoutException timedOut) {
            if (href != null && !href.isBlank()) {
                driver().get(href);
            }
            leftProduct = !driver().getCurrentUrl().contains("/p/");
        }
        home.dismissOverlays();
        Evidence.actual("Home href: " + href + " | URL after navigation: " + driver().getCurrentUrl() + " | Left product: " + leftProduct);
        Assert.assertFalse(driver().getCurrentUrl().contains("/p/"), driver().getCurrentUrl());
        Assert.assertTrue(home.searchBoxVisible());
    }

    @Test(enabled = false, description = "Desktop viewport")
    public void desktopLayout() {
        Evidence.id("TC-US-11");
        Evidence.expected("At 1440x1000 the search box is inside the viewport on the homepage.");
        driver().manage().window().setSize(new Dimension(1440, 1000));
        HomePage home = new HomePage(driver());
        home.openHome();
        Evidence.actual("Viewport search visible: " + home.searchInViewport() + " | Size 1440x1000");
        Assert.assertTrue(home.searchBoxVisible());
        Assert.assertTrue(home.searchInViewport());
    }

    @Test(description = "Mobile viewport")
    public void mobileLayout() {
        Evidence.id("TC-US-12");
        Evidence.expected("At 390x844 the homepage still exposes the search box inside the viewport.");
        try {
            driver().manage().window().setSize(new Dimension(390, 844));
            HomePage home = new HomePage(driver());
            home.openHome();
            boolean visible = home.searchBoxVisible() && home.searchInViewport();
            Evidence.actual("Mobile search visible in viewport: " + visible + " | URL: " + driver().getCurrentUrl());
            Assert.assertTrue(visible, "Search box was not usable at 390x844");
        } finally {
            driver().manage().window().setSize(new Dimension(1440, 1000));
        }
    }

    private static int pixels(String css) {
        if (Strings.blank(css)) {
            return 0;
        }
        String digits = css.replaceAll("[^0-9.]", "");
        if (digits.isBlank()) {
            return 0;
        }
        return (int) Math.round(Double.parseDouble(digits));
    }
}
