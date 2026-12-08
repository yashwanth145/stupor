package pages;

import org.openqa.selenium.WebDriver;
import utilities.ConfigReader;
import utilities.SiteGuard;
import utilities.Strings;

public class OrdersPage extends BasePage {
    public OrdersPage(WebDriver driver) {
        super(driver);
    }

    public String open() {
        driver.get(ConfigReader.baseUrl() + "account/orders");
        dismissOverlays();
        SiteGuard.throwIfBlocked(driver);
        return Strings.clip(bodyText(), 900);
    }
}
