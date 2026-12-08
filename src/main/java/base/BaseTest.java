package base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import listeners.TestListener;
import utilities.ConfigReader;
import utilities.Evidence;
import utilities.ScreenshotUtil;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

@Listeners(TestListener.class)
public abstract class BaseTest {
    private static final Logger LOG = LogManager.getLogger(BaseTest.class);
    private static final ThreadLocal<WebDriver> DRIVERS = new ThreadLocal<>();
    private static volatile String browserInfo = "Chrome";

    @BeforeClass(alwaysRun = true)
    public void launchBrowser() throws Exception {
        Files.createDirectories(Path.of("logs"));
        Files.createDirectories(Path.of("screenshots"));
        Files.createDirectories(Path.of("reports"));
        WebDriver driver = DriverFactory.create();
        DRIVERS.set(driver);
        if (driver instanceof RemoteWebDriver remote) {
            browserInfo = remote.getCapabilities().getBrowserName() + " " + remote.getCapabilities().getBrowserVersion()
                    + (ConfigReader.headless() ? " (headless)" : " (headed)");
        }
        LOG.info("Browser started: {}", browserInfo);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        WebDriver driver = DRIVERS.get();
        if (driver != null) {
            driver.quit();
            DRIVERS.remove();
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void prepare(Method method) {
        Evidence.reset();
        Evidence.module(moduleFor(method.getDeclaringClass().getSimpleName()));
        LOG.info("START {}.{}", method.getDeclaringClass().getSimpleName(), method.getName());
        WebDriver driver = driver();
        try {
            driver.getTitle();
        } catch (RuntimeException e) {
            LOG.warn("Browser session died. Starting a new one.");
            DRIVERS.set(DriverFactory.create());
        }
    }

    @AfterMethod(alwaysRun = true)
    public void capture(ITestResult result) {
        if (result.getAttribute("screenshot") != null) {
            return;
        }
        boolean take = result.getStatus() != ITestResult.SUCCESS || ConfigReader.screenshotOnPass();
        WebDriver driver = DRIVERS.get();
        if (take && driver != null) {
            String path = ScreenshotUtil.capture(driver, result.getMethod().getMethodName());
            if (path != null) {
                result.setAttribute("screenshot", path);
            }
        }
    }

    protected WebDriver driver() {
        WebDriver driver = DRIVERS.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver is not started");
        }
        return driver;
    }

    public static WebDriver currentDriver() {
        return DRIVERS.get();
    }

    public static String browserInfo() {
        return browserInfo;
    }

    public static String moduleFor(String className) {
        return switch (className) {
            case "ProductSearchTest" -> "Product Search";
            case "ProductComparisonTest" -> "Product Comparison";
            case "ProductAvailabilityTest" -> "Product Availability";
            case "ExchangeEligibilityTest" -> "Exchange Eligibility";
            case "DiscountValidationTest" -> "Discounts and Offers";
            case "CartIntegrationTest" -> "Shopping Cart";
            case "CheckoutNavigationTest" -> "Checkout Navigation";
            case "OrderTrackingTest" -> "Order Tracking";
            case "RegressionTest" -> "Regression";
            case "UsabilityTest" -> "Usability";
            default -> className;
        };
    }
}
