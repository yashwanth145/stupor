package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.ComparisonPage;
import pages.HomePage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utilities.ComparisonReporter;
import utilities.Evidence;
import utilities.ProductSnapshot;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ProductComparisonTest extends BaseTest {
    @Test(dataProvider = "comparison", dataProviderClass = DataProviders.class, description = "Compare two live products and write a difference report")
    public void compareTwoProducts(String id, String query, String category) {
        Evidence.id(id);
        Evidence.expected("Two live " + category + " results for '" + query
                + "' are compared. Flipkart's compare control is used when it is shown. Otherwise the report is built from the product pages. Differing fields are highlighted.");
        HomePage home = new HomePage(driver());
        home.openHome();
        home.search(query);
        SearchResultsPage results = new SearchResultsPage(driver());
        List<ProductSnapshot> listed = results.listings(6).stream().filter(item -> item.url.contains("/p/")).toList();
        Assert.assertTrue(listed.size() >= 2, "Need two product links for '" + query + "'. Found " + listed.size());
        ProductPage productPage = new ProductPage(driver());
        productPage.open(listed.get(0).url);
        ProductSnapshot left = productPage.snapshot();
        productPage.open(listed.get(1).url);
        ProductSnapshot right = productPage.snapshot();

        String nativeText = "";
        home.openHome();
        home.search(query);
        results = new SearchResultsPage(driver());
        if (results.compareControlsPresent()) {
            int selected = results.selectForCompare(2);
            if (selected >= 2 && results.openCompareTray()) {
                nativeText = new ComparisonPage(driver()).readComparison();
                Evidence.step("Flipkart compare view opened.");
            } else {
                Evidence.step("Add to Compare was present but the compare view did not open. Selected=" + selected);
            }
        } else {
            Evidence.step("This results page did not offer Add to Compare. The report uses the two product pages.");
        }
        String report = ComparisonReporter.write(id, left, right, nativeText);
        List<String> differences = left.differencesAgainst(right);
        Evidence.actual("A: " + left.name + " " + left.price.summary()
                + " | B: " + right.name + " " + right.price.summary()
                + " | Differences: " + differences + " | Report: " + report
                + " | Native compare captured: " + !nativeText.isBlank());
        Assert.assertTrue(Files.exists(Path.of(report)), "Comparison report was not written");
        Assert.assertFalse(left.name.isBlank() || right.name.isBlank(), "A product name was missing");
        Assert.assertFalse(differences.isEmpty(), "No differences were parsed between '" + left.name + "' and '" + right.name + "'");
    }
}
