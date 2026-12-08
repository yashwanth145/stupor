package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.SkipException;

public final class SiteGuard {
    private SiteGuard() {
    }

    public static void throwIfBlocked(WebDriver driver) {
        String text;
        try {
            text = driver.findElement(By.tagName("body")).getText().toLowerCase();
        } catch (RuntimeException e) {
            return;
        }
        if (text.contains("verify you are a human")
                || text.contains("are you a robot")
                || text.contains("unusual traffic")
                || text.contains("enter the captcha")
                || text.contains("complete the captcha")
                || text.contains("security check")) {
            throw new SkipException("Flipkart presented CAPTCHA or bot protection at " + driver.getCurrentUrl()
                    + ". The framework does not bypass it.");
        }
    }
}
