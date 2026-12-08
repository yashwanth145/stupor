package pages;

import org.openqa.selenium.WebDriver;
import utilities.Strings;

public class ComparisonPage extends BasePage {
    public ComparisonPage(WebDriver driver) {
        super(driver);
    }

    public String readComparison() {
        String text = bodyText();
        int footer = Strings.indexOfIgnoreCase(text, "Flipkart Internet Private Limited");
        if (footer > 200) {
            text = text.substring(0, footer);
        }
        return Strings.clip(text, 1500);
    }

    public boolean looksLikeCompare() {
        String url = driver.getCurrentUrl().toLowerCase();
        String text = bodyText().toLowerCase();
        return url.contains("compare") || text.contains("compare") && (text.contains("add to compare") || text.contains("specification"));
    }
}
