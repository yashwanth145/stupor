package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.ConfigReader;
import utilities.Evidence;
import utilities.ProductSnapshot;
import utilities.SiteGuard;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SearchResultsPage extends BasePage {
    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForResults() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.waitSeconds())).until(d ->
                    !d.findElements(By.cssSelector("div[data-id], a[href*='/p/']")).isEmpty() || noResultsMessage());
        } catch (TimeoutException e) {
            Evidence.step("Timed out waiting for result cards at " + driver.getCurrentUrl());
        }
        SiteGuard.throwIfBlocked(driver);
    }

    public boolean noResultsMessage() {
        String text = bodyText().toLowerCase();
        return text.contains("sorry, no results")
                || text.contains("no results found")
                || text.contains("couldn't find any")
                || text.contains("did not match any")
                || text.contains("0 results")
                || text.contains("we couldn't find");
    }

    public List<ProductSnapshot> listings(int max) {
        waitForResults();
        List<ProductSnapshot> fromCards = fromDataIdCards(max);
        if (!fromCards.isEmpty()) {
            return fromCards;
        }
        Map<String, ProductSnapshot> unique = new LinkedHashMap<>();
        for (WebElement link : driver.findElements(By.cssSelector("a[href*='/p/']"))) {
            if (unique.size() >= max) {
                break;
            }
            try {
                if (!shown(link)) {
                    continue;
                }
                String text = link.getText().replaceAll("\\s+", " ").trim();
                String href = absolutize(link.getAttribute("href"));
                if (!href.contains("/p/") || text.length() < 8) {
                    continue;
                }
                if (badgeOnly(text) || (text.toLowerCase().startsWith("ad ") && !text.contains("₹"))) {
                    continue;
                }
                unique.putIfAbsent(href.split("\\?")[0], ProductSnapshot.parse(text, href, text));
            } catch (StaleElementReferenceException ignored) {
                // The result list re-rendered.
            }
        }
        return new ArrayList<>(unique.values());
    }

    public boolean compareControlsPresent() {
        return driver.findElements(By.xpath("//*[normalize-space(.)='Add to Compare']")).stream().anyMatch(this::shown);
    }

    public int selectForCompare(int count) {
        int selected = 0;
        List<WebElement> labels = driver.findElements(By.xpath("//*[normalize-space(.)='Add to Compare']"));
        for (WebElement label : labels) {
            if (selected >= count) {
                break;
            }
            if (!shown(label)) {
                continue;
            }
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", label);
            safeClick(label);
            selected++;
        }
        Evidence.step("Add to Compare clicks: " + selected);
        return selected;
    }

    public boolean openCompareTray() {
        boolean opened = clickLabel("COMPARE", true) || clickLabel("Compare", true);
        if (opened) {
            useLatestWindow();
            try {
                new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                        d.getCurrentUrl().toLowerCase().contains("compare")
                                || d.findElement(By.tagName("body")).getText().toLowerCase().contains("compare"));
            } catch (RuntimeException ignored) {
                opened = driver.getCurrentUrl().toLowerCase().contains("compare");
            }
        }
        return opened;
    }

    private List<ProductSnapshot> fromDataIdCards(int max) {
        List<ProductSnapshot> products = new ArrayList<>();
        for (WebElement card : driver.findElements(By.cssSelector("div[data-id]"))) {
            if (products.size() >= max) {
                break;
            }
            try {
                String text = card.getText();
                if (text == null || text.isBlank()) {
                    continue;
                }
                String href = "";
                String name = "";
                for (WebElement link : card.findElements(By.cssSelector("a[href*='/p/']"))) {
                    String linkText = link.getText().replaceAll("\\s+", " ").trim();
                    if (name.isBlank() && linkText.length() > 8 && !linkText.contains("₹") && !badgeOnly(linkText)) {
                        name = linkText;
                    }
                    if (href.isBlank()) {
                        href = absolutize(link.getAttribute("href"));
                    }
                }
                if (name.isBlank()) {
                    name = text.lines().map(String::trim)
                            .filter(line -> line.length() > 8 && !line.contains("₹") && !line.equalsIgnoreCase("Add to Compare"))
                            .findFirst().orElse("");
                }
                if (name.isBlank() || !href.contains("/p/") || badgeOnly(name)) {
                    continue;
                }
                products.add(ProductSnapshot.parse(name, href, text));
            } catch (StaleElementReferenceException ignored) {
                // Skip a card that refreshed.
            }
        }
        return products;
    }

    private static boolean badgeOnly(String name) {
        String normalized = name.replaceAll("\\s+", " ").trim().toLowerCase();
        return normalized.equals("bestseller")
                || normalized.equals("trending")
                || normalized.equals("ad")
                || normalized.equals("live")
                || normalized.equals("sponsored");
    }
}
