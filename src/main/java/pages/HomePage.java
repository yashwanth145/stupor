package pages;

import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void clickLogoOrHome() {
        if (!clickLabel("Home", true) && !linkVisible("Home")) {
            driver.get(utilities.ConfigReader.baseUrl());
            return;
        }
        if (linkVisible("Home")) {
            driver.findElements(org.openqa.selenium.By.linkText("Home")).stream().filter(this::shown).findFirst()
                    .ifPresent(this::safeClick);
        }
    }
}
