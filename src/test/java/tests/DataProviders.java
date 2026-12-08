package tests;

import org.testng.annotations.DataProvider;
import utilities.ExcelUtil;

public final class DataProviders {
    private DataProviders() {
    }

    @DataProvider(name = "products")
    public static Object[][] products() {
        return ExcelUtil.table("Products", "TestId", "SearchQuery", "Category", "Token");
    }

    @DataProvider(name = "pincodes")
    public static Object[][] pincodes() {
        return ExcelUtil.table("Pincodes", "TestId", "Pincode", "Kind");
    }

    @DataProvider(name = "negativeSearch")
    public static Object[][] negativeSearch() {
        return ExcelUtil.table("NegativeSearch", "TestId", "SearchQuery", "Kind");
    }

    @DataProvider(name = "suggestions")
    public static Object[][] suggestions() {
        return ExcelUtil.table("Suggestions", "TestId", "Prefix", "Token");
    }

    @DataProvider(name = "comparison")
    public static Object[][] comparison() {
        return ExcelUtil.table("Comparison", "TestId", "SearchQuery", "Category");
    }
}
