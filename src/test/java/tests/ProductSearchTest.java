package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.Evidence;
import utilities.ProductSnapshot;
import utilities.Strings;

import java.util.List;
import java.util.stream.Collectors;

public class ProductSearchTest extends BaseTest {
    @Test(description = "Homepage identifies Flipkart and shows search")
    public void homepageLoads() {
        Evidence.id("TC-HOME-01");
        Evidence.expected("The live Flipkart homepage loads, the title identifies the store, and the search box is visible.");
        HomePage home = new HomePage(driver());
        home.openHome();
        String title = driver().getTitle();
        boolean search = home.searchBoxVisible();
        Evidence.actual("Title: " + title + " | Search visible: " + search + " | URL: " + driver().getCurrentUrl());
        Assert.assertTrue(title.toLowerCase().contains("flipkart") || title.toLowerCase().contains("online shopping"), title);
        Assert.assertTrue(search, "Search box was not visible");
    }

    @Test(dataProvider = "products", dataProviderClass = DataProviders.class, description = "Keyword search returns priced products")
    public void searchShowsMatchingProducts(String id, String query, String category, String token) {
        Evidence.id(id);
        Evidence.expected("Searching '" + query + "' (" + category + ") returns live results whose text contains '"
                + token + "' and a price. Exact catalog titles are not assumed.");
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search(query);
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(8);
        String sample = products.stream().map(product -> product.name).limit(4).collect(Collectors.joining(" | "));
        boolean tokenHit = products.stream().anyMatch(product ->
                product.name.toLowerCase().contains(token.toLowerCase())
                        || product.rawText.toLowerCase().contains(token.toLowerCase()));
        boolean priced = products.stream().anyMatch(product -> product.rawText.contains("₹") || product.price.selling() != null);
        Evidence.actual("Parsed results: " + products.size() + ". Sample: " + sample
                + ". Token matched: " + tokenHit + ". Price visible: " + priced + ". URL: " + driver().getCurrentUrl());
        Assert.assertFalse(products.isEmpty(), "No product cards were parsed at " + driver().getCurrentUrl());
        Assert.assertTrue(tokenHit, "No parsed result contained '" + token + "'. Sample: " + sample);
        Assert.assertTrue(priced, "No rupee price was visible in the parsed results");
    }

    @Test(dataProvider = "suggestions", dataProviderClass = DataProviders.class, description = "Partial query shows suggestions")
    public void searchSuggestions(String id, String prefix, String token) {
        Evidence.id(id);
        Evidence.expected("Typing '" + prefix + "' into the live search box shows at least one suggestion containing '" + token + "'.");
        HomePage home = new HomePage(driver());
        home.openHome();
        home.typeInSearch(prefix);
        List<String> suggestions = home.suggestions(prefix);
        Evidence.actual("Suggestions: " + suggestions);
        Assert.assertFalse(suggestions.isEmpty(), "No suggestion list was rendered for '" + prefix + "'");
        Assert.assertTrue(suggestions.stream().anyMatch(item -> item.toLowerCase().contains(token.toLowerCase())),
                "Suggestions did not contain '" + token + "': " + suggestions);
    }

    @Test(dataProvider = "negativeSearch", dataProviderClass = DataProviders.class, description = "Empty and invalid searches")
    public void emptyAndInvalidSearch(String id, String query, String kind) {
        Evidence.id(id);
        HomePage home = new HomePage(driver());
        home.openHome();
        if ("empty".equalsIgnoreCase(kind)) {
            Evidence.expected("Submitting an empty query does not open a keyword results URL.");
            String before = driver().getCurrentUrl();
            home.search(query, false);
            String after = driver().getCurrentUrl();
            boolean noKeyword = after.equals(before) || !after.matches("(?i).*[?&]q=[^&]+.*");
            Evidence.actual("Before: " + before + " | After: " + after);
            Assert.assertTrue(noKeyword, "Empty search navigated to " + after);
            return;
        }
        Evidence.expected("A nonsense query does not return a product whose title is that exact string. Any no-results message is recorded.");
        home.search(query);
        SearchResultsPage results = new SearchResultsPage(driver());
        List<ProductSnapshot> products = results.listings(5);
        String sample = products.stream().map(product -> product.name).limit(4).collect(Collectors.joining(" | "));
        boolean exact = products.stream().anyMatch(product -> product.name.toLowerCase().contains(query.toLowerCase()));
        boolean emptyState = results.noResultsMessage();
        Evidence.actual("No-results message: " + emptyState + ". Exact token in a title: " + exact + ". Sample: " + sample
                + ". URL: " + driver().getCurrentUrl());
        Assert.assertFalse(exact, "A result title contained the nonsense query. Sample: " + sample);
        Assert.assertTrue(emptyState || !products.isEmpty() || driver().getCurrentUrl().contains("search") || driver().getCurrentUrl().contains("q="),
                "Invalid search did not reach a results or empty state. URL: " + driver().getCurrentUrl());
    }

    @Test(description = "Opened product shows name, price, rating, and highlights")
    public void productDetailsShowNamePriceRatingAndHighlights() {
        Evidence.id("TC-PDP-01");
        Evidence.expected("The first live Samsung Galaxy result opens a product page with a name, a rupee price, a rating, and highlight or specification text.");
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search("Samsung Galaxy");
        List<ProductSnapshot> products = new SearchResultsPage(driver()).listings(4);
        Assert.assertFalse(products.isEmpty(), "Search returned no products to open");
        ProductPage page = new ProductPage(driver());
        page.open(products.get(0).url);
        var snapshot = page.snapshot();
        String highlights = page.highlights();
        Evidence.actual("Name: " + snapshot.name + " | " + snapshot.price.summary()
                + " | Rating: " + snapshot.rating + " | Highlights: " + Strings.clip(highlights, 240));
        Assert.assertFalse(snapshot.name.isBlank(), "Product name was empty");
        Assert.assertTrue(snapshot.name.toLowerCase().contains("samsung") || snapshot.rawText.toLowerCase().contains("samsung"), snapshot.name);
        Assert.assertTrue(snapshot.price.selling() != null || snapshot.rawText.contains("₹"), snapshot.price.summary());
        Assert.assertFalse(snapshot.rating.isBlank(), "Rating was not found on the product page");
        Assert.assertTrue(highlights.length() > 15 || !snapshot.ram.isBlank(), "Highlights were not found. Page snippet: " + Strings.clip(snapshot.rawText, 300));
    }
}
