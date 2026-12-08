package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.ConfigReader;
import utilities.Evidence;
import utilities.SiteGuard;
import utilities.Strings;
import utilities.WaitUtil;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WaitUtil wait;
    protected final JavascriptExecutor js;
    protected final Logger log = LogManager.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtil(driver);
        this.js = (JavascriptExecutor) driver;
    }

    public void openHome() {
        driver.get(ConfigReader.baseUrl());
        dismissOverlays();
        applySessionCookie();
        SiteGuard.throwIfBlocked(driver);
    }

    public void dismissOverlays() {
        try {
            driver.switchTo().alert().dismiss();
        } catch (NoAlertPresentException ignored) {
            // No browser alert is present.
        }
        By close = By.xpath("//span[@role='button' and (normalize-space(.)='✕' or normalize-space(.)='×' or normalize-space(.)='X')]"
                + " | //button[normalize-space(.)='✕' or normalize-space(.)='×']");
        for (int attempt = 0; attempt < 2; attempt++) {
            boolean clicked = false;
            for (WebElement el : driver.findElements(close)) {
                if (shown(el)) {
                    safeClick(el);
                    clicked = true;
                    break;
                }
            }
            if (!clicked) {
                break;
            }
        }
    }

    public String bodyText() {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                return driver.findElement(By.tagName("body")).getText();
            } catch (RuntimeException e) {
                // The live page re-rendered while the text was being read.
            }
        }
        return "";
    }

    public String between(String start, String end) {
        String text = bodyText();
        int from = Strings.indexOfIgnoreCase(text, start);
        if (from < 0) {
            return "";
        }
        int to = end == null ? -1 : Strings.indexOfIgnoreCase(text, end, from + start.length());
        if (to < 0) {
            to = Math.min(text.length(), from + 1200);
        }
        return text.substring(from, to).trim();
    }

    public boolean searchBoxVisible() {
        return driver.findElements(By.cssSelector("input[name='q']")).stream().anyMatch(this::shown);
    }

    public boolean searchInViewport() {
        Object result = js.executeScript(
                "const boxes=[...document.querySelectorAll(\"input[name='q']\")].filter(el => el.offsetParent !== null);"
                        + "if (!boxes.length) return false;"
                        + "const r=boxes[0].getBoundingClientRect();"
                        + "return r.width > 40 && r.top >= 0 && r.left >= -2 && r.bottom <= window.innerHeight + 2 && r.right <= window.innerWidth + 2;");
        return Boolean.TRUE.equals(result);
    }

    public String searchFontSize() {
        WebElement box = displayedSearchBox();
        return box.getCssValue("font-size");
    }

    public boolean linkVisible(String name) {
        if (driver.findElements(By.linkText(name)).stream().anyMatch(this::shown)) {
            return true;
        }
        return driver.findElements(By.partialLinkText(name)).stream().anyMatch(this::shown);
    }

    public void search(String query) {
        search(query, query != null && !query.isBlank());
    }

    public void search(String query, boolean allowUrlFallback) {
        dismissOverlays();
        Evidence.step("Search box query: '" + query + "'");
        try {
            WebElement firstBox = displayedSearchBox();
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", firstBox);
            safeClick(firstBox);
            try {
                new WebDriverWait(driver, Duration.ofSeconds(4)).until(d -> {
                    String readonly = firstBox.getAttribute("readonly");
                    return readonly == null || readonly.isBlank() || "false".equalsIgnoreCase(readonly);
                });
            } catch (TimeoutException ignored) {
                Evidence.step("Search box remained readonly. Typing was still attempted.");
            }
            WebElement box = displayedSearchBox();
            box.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            box.sendKeys(Keys.BACK_SPACE);
            if (query != null && !query.isEmpty()) {
                box.sendKeys(query);
            }
            String before = driver.getCurrentUrl();
            box.sendKeys(Keys.ENTER);
            boolean moved = wait.untilOrFalse(d -> {
                if (query == null || query.isBlank()) {
                    return true;
                }
                String url = d.getCurrentUrl();
                return !url.equals(before) && (url.contains("q=") || url.contains("/search"));
            }, 12);
            if (!moved && query != null && !query.isBlank()) {
                throw new TimeoutException("Search did not leave the current page");
            }
            Evidence.step("Search was submitted from the live search box. URL: " + driver.getCurrentUrl());
        } catch (RuntimeException uiFailure) {
            if (!allowUrlFallback) {
                Evidence.step("Empty search stayed on the UI path: " + uiFailure.getClass().getSimpleName());
                return;
            }
            Evidence.step("Search box path failed (" + uiFailure.getClass().getSimpleName() + "). Opening the live search URL.");
            String url = ConfigReader.baseUrl() + "search?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8) + "&marketplace=FLIPKART";
            driver.get(url);
        }
        dismissOverlays();
        SiteGuard.throwIfBlocked(driver);
    }

    public void typeInSearch(String text) {
        dismissOverlays();
        WebElement box = displayedSearchBox();
        safeClick(box);
        box = displayedSearchBox();
        box.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        box.sendKeys(Keys.BACK_SPACE);
        box.sendKeys(text);
    }

    public List<String> suggestions(String prefix) {
        String needle = prefix.toLowerCase();
        wait.untilOrFalse(d -> !suggestionTexts(needle).isEmpty(), 8);
        return suggestionTexts(needle);
    }

    public boolean paymentFieldsVisible() {
        for (WebElement input : driver.findElements(By.cssSelector("input, textarea"))) {
            try {
                if (!shown(input)) {
                    continue;
                }
                String blob = (attr(input, "name") + " " + attr(input, "id") + " " + attr(input, "placeholder")
                        + " " + attr(input, "autocomplete") + " " + attr(input, "aria-label")).toLowerCase();
                if (blob.contains("cc-number") || blob.contains("cc-csc") || blob.contains("cardnumber")
                        || blob.contains("card number") || blob.contains("cvv") || blob.contains("upi id")) {
                    return true;
                }
            } catch (RuntimeException ignored) {
                // Stale inputs are ignored.
            }
        }
        for (WebElement label : driver.findElements(By.xpath("//label|//span|//div"))) {
            if (!shown(label)) {
                continue;
            }
            String text = label.getText().replaceAll("\\s+", " ").trim().toLowerCase();
            if (text.equals("cvv") || text.equals("card number") || text.equals("upi id") || text.equals("enter upi id")) {
                return true;
            }
        }
        return false;
    }

    public boolean loginWall() {
        String url = driver.getCurrentUrl().toLowerCase();
        String text = bodyText().toLowerCase();
        if (url.contains("/login")) {
            return true;
        }
        boolean phone = driver.findElements(By.cssSelector("input[type='tel']")).stream().anyMatch(this::shown);
        return phone && (text.contains("otp") || text.contains("phone") || text.contains("mobile") || text.contains("continue"));
    }

    protected WebElement displayedSearchBox() {
        for (WebElement box : driver.findElements(By.cssSelector("input[name='q']"))) {
            if (shown(box)) {
                return box;
            }
        }
        throw new org.openqa.selenium.NoSuchElementException("Visible input[name=q] was not found at " + driver.getCurrentUrl());
    }

    protected boolean clickLabel(String label, boolean exact) {
        WebElement best = smallest(label, exact, 90);
        if (best == null) {
            return false;
        }
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", best);
        safeClick(best);
        return true;
    }

    protected boolean shown(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (RuntimeException e) {
            return false;
        }
    }

    protected void safeClick(WebElement element) {
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            dismissOverlays();
            js.executeScript("arguments[0].click();", element);
        }
    }

    protected String absolutize(String href) {
        if (href == null || href.isBlank()) {
            return "";
        }
        if (href.startsWith("http")) {
            return href;
        }
        if (href.startsWith("//")) {
            return "https:" + href;
        }
        if (href.startsWith("/")) {
            return "https://www.flipkart.com" + href;
        }
        return ConfigReader.baseUrl() + href;
    }

    protected void useLatestWindow() {
        if (driver.getWindowHandles().size() > 1) {
            List<String> handles = new ArrayList<>(driver.getWindowHandles());
            driver.switchTo().window(handles.get(handles.size() - 1));
        }
    }

    private WebElement smallest(String label, boolean exact, int maxLength) {
        String needle = label.toLowerCase();
        String xpath = exact
                ? "//*[self::button or self::a or self::span or self::div or self::label][translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='" + needle + "']"
                : "//*[self::button or self::a or self::span or self::div or self::label][contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + needle + "')]";
        WebElement best = null;
        int bestLength = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath(xpath))) {
            if (!shown(el)) {
                continue;
            }
            String text = el.getText().replaceAll("\\s+", " ").trim();
            if (text.length() <= maxLength && text.length() < bestLength) {
                best = el;
                bestLength = text.length();
            }
        }
        return best;
    }

    private List<String> suggestionTexts(String needle) {
        List<String> matches = new ArrayList<>();
        for (WebElement el : driver.findElements(By.xpath("//a|//li|//*[@role='option']"))) {
            if (!shown(el)) {
                continue;
            }
            String text = el.getText().replaceAll("\\s+", " ").trim();
            if (text.length() < 2 || text.length() > 80 || !text.toLowerCase().contains(needle)) {
                continue;
            }
            int y = el.getRect().getY();
            if (y < 30 || y > 560) {
                continue;
            }
            if (!matches.contains(text)) {
                matches.add(text);
            }
            if (matches.size() == 8) {
                break;
            }
        }
        return matches;
    }

    private void applySessionCookie() {
        String raw = ConfigReader.get("session.cookie");
        if (raw.isBlank() || !driver.getCurrentUrl().contains("flipkart.com")) {
            return;
        }
        for (String part : raw.split(";")) {
            String[] pair = part.trim().split("=", 2);
            if (pair.length != 2 || pair[0].isBlank()) {
                continue;
            }
            try {
                driver.manage().addCookie(new org.openqa.selenium.Cookie.Builder(pair[0].trim(), pair[1].trim())
                        .domain(".flipkart.com")
                        .path("/")
                        .build());
            } catch (RuntimeException ignored) {
                // A rejected cookie is left unset. OTP is never entered.
            }
        }
        driver.navigate().refresh();
        Evidence.step("Applied the configured authorized session cookie.");
    }

    private static String attr(WebElement element, String name) {
        String value = element.getAttribute(name);
        return value == null ? "" : value;
    }
}
