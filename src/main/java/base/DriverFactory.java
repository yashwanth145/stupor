package base;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.WebDriver;
import utilities.ConfigReader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public final class DriverFactory {
    private DriverFactory() {
    }

    public static WebDriver create() {
        ChromeOptions options = new ChromeOptions();
        Path binary = chromeBinary();
        if (binary != null) {
            options.setBinary(binary.toString());
        }
        options.addArguments("--window-size=1440,1000");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
        options.setExperimentalOption("useAutomationExtension", false);
        if (ConfigReader.headless()) {
            options.addArguments("--headless=new");
            options.addArguments("--disable-gpu");
        }
        Path driverPath = chromeDriver();
        WebDriver driver;
        if (driverPath != null) {
            ChromeDriverService service = new ChromeDriverService.Builder()
                    .usingDriverExecutable(driverPath.toFile())
                    .build();
            driver = new ChromeDriver(service, options);
        } else {
            driver = new ChromeDriver(options);
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.pageLoadSeconds()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
        driver.manage().window().setSize(new org.openqa.selenium.Dimension(1440, 1000));
        return driver;
    }

    private static Path chromeBinary() {
        String configured = firstNonBlank(System.getenv("CHROME_BINARY"), ConfigReader.get("chrome.binary"));
        if (!configured.isBlank()) {
            return Path.of(configured);
        }
        return firstExisting(
                "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
                "/Applications/Google Chrome for Testing.app/Contents/MacOS/Google Chrome for Testing",
                "tools/chrome-mac-arm64/Google Chrome for Testing.app/Contents/MacOS/Google Chrome for Testing",
                "tools/chrome-mac-x64/Google Chrome for Testing.app/Contents/MacOS/Google Chrome for Testing",
                "tools/chrome-linux64/chrome",
                "C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe");
    }

    private static Path chromeDriver() {
        String configured = firstNonBlank(System.getenv("CHROMEDRIVER"), ConfigReader.get("chromedriver.path"));
        if (!configured.isBlank() && Files.exists(Path.of(configured))) {
            return Path.of(configured);
        }
        return firstExisting(
                "tools/chromedriver-mac-arm64/chromedriver",
                "tools/chromedriver-mac-x64/chromedriver",
                "tools/chromedriver-linux64/chromedriver",
                "tools/chromedriver-win64/chromedriver.exe");
    }

    private static Path firstExisting(String... candidates) {
        Path root = Path.of(System.getProperty("user.dir"));
        for (String candidate : candidates) {
            Path path = Path.of(candidate);
            if (!path.isAbsolute()) {
                path = root.resolve(candidate);
            }
            if (Files.exists(path)) {
                return path;
            }
        }
        return null;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }
}
