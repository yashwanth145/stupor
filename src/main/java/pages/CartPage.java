package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.ConfigReader;
import utilities.Evidence;
import utilities.PriceMath;
import utilities.Strings;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CartPage extends BasePage {
    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        dismissOverlays();
        if (!driver.getCurrentUrl().contains("viewcart")) {
            if (clickLabel("Go to cart", true) || clickLabel("Go to Cart", true)) {
                wait.untilOrFalse(d -> d.getCurrentUrl().contains("viewcart"), 8);
            }
            if (!driver.getCurrentUrl().contains("viewcart")) {
                driver.get(ConfigReader.baseUrl() + "viewcart");
            }
        }
        useLatestWindow();
        dismissOverlays();
        utilities.SiteGuard.throwIfBlocked(driver);
        wait.untilOrFalse(d -> driver.getCurrentUrl().contains("viewcart") && bodyText().length() > 40, 20);
        Evidence.step("Cart URL: " + driver.getCurrentUrl());
    }

    public boolean loginRequired() {
        return loginWall() || driver.getCurrentUrl().toLowerCase().contains("login");
    }

    public boolean empty() {
        String text = bodyText().toLowerCase();
        return text.contains("your cart is empty") || text.contains("missing cart items") || text.contains("cart is empty");
    }

    public List<String> itemNames() {
        Set<String> names = new LinkedHashSet<>();
        for (WebElement link : driver.findElements(By.cssSelector("a[href*='/p/']"))) {
            if (!shown(link)) {
                continue;
            }
            String text = link.getText().replaceAll("\\s+", " ").trim();
            if (text.length() > 8 && !text.contains("₹")) {
                names.add(text);
            }
        }
        return new ArrayList<>(names);
    }

    public String text() {
        return Strings.clip(bodyText(), 800);
    }

    public Integer quantity() {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("Qty:\\s*(\\d+)").matcher(bodyText());
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        for (WebElement input : driver.findElements(By.cssSelector("input"))) {
            if (!shown(input)) {
                continue;
            }
            String value = input.getAttribute("value");
            if (value != null && value.matches("\\d")) {
                return Integer.parseInt(value);
            }
        }
        return null;
    }

    public boolean increaseQuantity() {
        Integer current = quantity();
        if (clickQuantity(true)) {
            return true;
        }
        return chooseQty(current == null ? 2 : current + 1);
    }

    public boolean decreaseQuantity() {
        Integer current = quantity();
        if (clickQuantity(false)) {
            return true;
        }
        if (current == null || current <= 1) {
            return false;
        }
        return chooseQty(current - 1);
    }

    public boolean removeFirst() {
        boolean clicked = false;
        for (int attempt = 0; attempt < 2 && !clicked; attempt++) {
            try {
                clicked = clickLabel("Remove", true);
            } catch (RuntimeException e) {
                clicked = false;
            }
        }
        if (clicked) {
            try {
                clickLabel("Remove", true);
            } catch (RuntimeException ignored) {
                // The confirmation button was already gone.
            }
        }
        Evidence.step("Remove clicked: " + clicked);
        return clicked;
    }

    public PriceMath.PriceDetails prices() {
        return PriceMath.from(bodyText());
    }

    private boolean chooseQty(int target) {
        if (!clickContainsQty()) {
            return false;
        }
        String wanted = String.valueOf(target);
        for (WebElement el : driver.findElements(By.xpath("//*[normalize-space(.)='" + wanted + "']"))) {
            try {
                if (shown(el) && el.getText().trim().equals(wanted) && el.getRect().getHeight() < 80 && el.getRect().getWidth() < 160) {
                    safeClick(el);
                    Evidence.step("Selected quantity " + wanted);
                    return true;
                }
            } catch (RuntimeException ignored) {
                // The quantity menu closed while it was being read.
            }
        }
        return false;
    }

    private boolean clickContainsQty() {
        WebElement best = null;
        int bestLength = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath("//*[contains(normalize-space(.),'Qty:')]"))) {
            if (!shown(el)) {
                continue;
            }
            String text = el.getText().replaceAll("\\s+", " ").trim();
            if (text.startsWith("Qty:") && text.length() < 12 && text.length() < bestLength) {
                best = el;
                bestLength = text.length();
            }
        }
        if (best == null) {
            return false;
        }
        safeClick(best);
        return true;
    }

    private boolean clickQuantity(boolean increase) {
        String aria = increase ? "increase" : "decrease";
        String symbol = increase ? "+" : "−";
        String hyphen = increase ? "+" : "-";
        for (WebElement el : driver.findElements(By.cssSelector("button, div, span"))) {
            if (!shown(el)) {
                continue;
            }
            String label = (el.getText() + " " + attr(el, "aria-label")).replaceAll("\\s+", " ").trim().toLowerCase();
            if (label.equals(symbol) || label.equals(hyphen) || label.contains(aria)) {
                safeClick(el);
                Evidence.step((increase ? "Increased" : "Decreased") + " quantity");
                return true;
            }
        }
        return false;
    }

    private static String attr(WebElement element, String name) {
        String value = element.getAttribute(name);
        return value == null ? "" : value;
    }
}
