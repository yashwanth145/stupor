package tests;

import org.testng.annotations.DataProvider;
import utilities.ExcelUtil;

public final class DataProviders {
    private DataProviders() {
    }

    @DataProvider(name = "products")
    public static Object[][] products() {
        return limit(ExcelUtil.table("Products", "TestId", "SearchQuery", "Category", "Token"), 1);
    }

    @DataProvider(name = "pincodes")
    public static Object[][] pincodes() {
        Object[][] all = ExcelUtil.table("Pincodes", "TestId", "Pincode", "Kind");
        if (all.length < 3) {
            return limit(all, 2);
        }
        return new Object[][] {all[0], all[2]};
    }

    @DataProvider(name = "negativeSearch")
    public static Object[][] negativeSearch() {
        Object[][] all = ExcelUtil.table("NegativeSearch", "TestId", "SearchQuery", "Kind");
        if (all.length < 2) {
            return all;
        }
        return new Object[][] {all[1]};
    }

    @DataProvider(name = "suggestions")
    public static Object[][] suggestions() {
        return limit(ExcelUtil.table("Suggestions", "TestId", "Prefix", "Token"), 1);
    }

    @DataProvider(name = "comparison")
    public static Object[][] comparison() {
        return limit(ExcelUtil.table("Comparison", "TestId", "SearchQuery", "Category"), 1);
    }

    private static Object[][] limit(Object[][] rows, int max) {
        if (rows.length <= max) {
            return rows;
        }
        Object[][] cut = new Object[max][];
        System.arraycopy(rows, 0, cut, 0, max);
        return cut;
    }
}
