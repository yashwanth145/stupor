package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;

public final class WaitUtil {
    private final WebDriver driver;
    private final Duration timeout;

    public WaitUtil(WebDriver driver) {
        this.driver = driver;
        this.timeout = Duration.ofSeconds(ConfigReader.waitSeconds());
    }

    public WebElement visible(By locator) {
        return newWait().ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public boolean appears(By locator, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public <T> T until(Function<WebDriver, T> condition) {
        return newWait().ignoring(StaleElementReferenceException.class).until(condition);
    }

    public boolean untilOrFalse(Function<WebDriver, Boolean> condition, int seconds) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .ignoring(StaleElementReferenceException.class)
                    .until(condition);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private WebDriverWait newWait() {
        return new WebDriverWait(driver, timeout);
    }
}
