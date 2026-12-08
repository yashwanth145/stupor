package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import utilities.ConfigReader;
import utilities.Evidence;
import utilities.ProductSnapshot;
import utilities.SiteGuard;
import utilities.Strings;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ProductPage extends BasePage {
    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void open(String url) {
        if (Strings.blank(url)) {
            throw new IllegalArgumentException("Product URL is blank");
        }
        driver.get(url);
        dismissOverlays();
        SiteGuard.throwIfBlocked(driver);
        new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.waitSeconds())).until(d ->
                d.findElements(By.tagName("h1")).stream().anyMatch(h -> shown(h) && !h.getText().isBlank()));
    }

    public String productName() {
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                for (WebElement heading : driver.findElements(By.tagName("h1"))) {
                    if (shown(heading) && !heading.getText().isBlank()) {
                        return heading.getText().trim();
                    }
                }
                return "";
            } catch (RuntimeException e) {
                // Heading was replaced while it was being read.
            }
        }
        return "";
    }

    public ProductSnapshot snapshot() {
        String raw = bodyText();
        int similar = Strings.indexOfIgnoreCase(raw, "Similar Products");
        if (similar > 250) {
            raw = raw.substring(0, similar);
        }
        int footer = Strings.indexOfIgnoreCase(raw, "Flipkart Internet Private Limited");
        if (footer > 400) {
            raw = raw.substring(0, footer);
        }
        return ProductSnapshot.parse(productName(), driver.getCurrentUrl(), raw);
    }

    public String highlights() {
        String block = between("Product highlights", "All details");
        if (block.length() < 20) {
            block = between("Specifications", "Ratings & Reviews");
        }
        return block;
    }

    public boolean imageLoaded() {
        Object result = js.executeScript(
                "const imgs=[...document.images];"
                        + "return imgs.some(img => img.naturalWidth > 20 && img.src && !img.src.startsWith('data:'));");
        return Boolean.TRUE.equals(result);
    }

    public String priceFontSize() {
        for (WebElement el : driver.findElements(By.xpath("//*[starts-with(normalize-space(.),'₹')]"))) {
            if (!shown(el)) {
                continue;
            }
            String text = el.getText().replaceAll("\\s+", " ").trim();
            if (text.length() < 20 && text.matches("₹[0-9,]+")) {
                return el.getCssValue("font-size");
            }
        }
        return "";
    }

    public String purchaseAction() {
        if (smallestVisible("add to cart") != null) {
            return "Add to cart";
        }
        if (smallestVisible("buy now") != null) {
            return "Buy now";
        }
        if (smallestVisible("notify me") != null) {
            return "Notify me";
        }
        return "";
    }

    public String addToCart() {
        dismissOverlays();
        WebElement button = smallestVisible("add to cart");
        if (button == null) {
            if (smallestVisible("go to cart") != null) {
                String observed = "ALREADY_IN_CART. URL: " + driver.getCurrentUrl();
                Evidence.step(observed);
                return observed;
            }
            String observed = "NOT_OFFERED. Visible purchase text: " + Strings.clip(purchaseArea(), 240);
            Evidence.step(observed);
            return observed;
        }
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", button);
        safeClick(button);
        if (!cartAccepted()) {
            selectSizeIfPrompted();
            WebElement again = smallestVisible("add to cart");
            if (again != null) {
                safeClick(again);
            }
        }
        boolean accepted = cartAccepted() || wait.untilOrFalse(d -> cartAccepted(), 8);
        if (!accepted) {
            String observed = "NOT_ADDED. Add to cart did not change the purchase button. " + Strings.clip(purchaseArea(), 200);
            Evidence.step(observed);
            return observed;
        }
        String observed = "CLICKED. URL: " + driver.getCurrentUrl();
        Evidence.step(observed);
        return observed;
    }

    private boolean cartAccepted() {
        if (driver.getCurrentUrl().contains("viewcart")) {
            return true;
        }
        return smallestVisible("go to cart") != null;
    }

    public PincodeResult applyPincode(String pin) {
        Evidence.step("Delivery PIN " + pin);
        dismissOverlays();
        if (applyClassicPincode(pin)) {
            return new PincodeResult(pin, true, "Classic PIN field used. " + deliveryBlock());
        }
        boolean opened = clickLabel("Select delivery location", true) || clickLabel("Change", true)
                || clickLabel("Change pincode to exchange item", false);
        if (!opened) {
            clickLabel("delivery location", false);
        }
        WebElement box = pinBox();
        if (box == null) {
            return new PincodeResult(pin, false, "PIN input was not shown. " + deliveryBlock());
        }
        safeClick(box);
        box.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        box.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        box.sendKeys(Keys.BACK_SPACE);
        box.sendKeys(pin);
        WebElement suggestion = null;
        if (pin.matches("\\d{6}")) {
            try {
                suggestion = new WebDriverWait(driver, Duration.ofSeconds(8)).until(d -> addressSuggestion(pin));
            } catch (TimeoutException ignored) {
                suggestion = null;
            }
        }
        String resolved = "";
        for (int attempt = 0; attempt < 2 && suggestion != null && !resolvedToPin(resolved, pin); attempt++) {
            try {
                Evidence.step("Address suggestion: " + Strings.clip(suggestion.getText(), 120));
                clickAddressRow(suggestion);
                wait.untilOrFalse(d -> resolvedToPin(deliveryBlock(), pin) || mapPinFailed(), 8);
                if (mapPinFailed() && clickLabel("Try Again", true)) {
                    Evidence.step("Map pin failed. Clicked Try Again.");
                    wait.untilOrFalse(d -> resolvedToPin(deliveryBlock(), pin) || !mapPinFailed(), 8);
                }
                resolved = deliveryBlock();
                if (resolvedToPin(resolved, pin) && clickLabel("Confirm", true)) {
                    Evidence.step("Confirmed the offered delivery location");
                    wait.untilOrFalse(d -> !deliveryBlock().toLowerCase().contains("place pin on the exact location"), 8);
                }
            } catch (org.openqa.selenium.StaleElementReferenceException stale) {
                Evidence.step("Address list refreshed. Retrying the suggestion click.");
                suggestion = addressSuggestion(pin);
            }
        }
        String after = deliveryBlock();
        boolean applied = resolvedToPin(resolved.isBlank() ? after : resolved, pin)
                && !after.toLowerCase().contains("location not set");
        if (!applied) {
            return new PincodeResult(pin, false, "PIN " + pin + " was not accepted as the delivery pincode. " + after);
        }
        return new PincodeResult(pin, true, "Delivery location applied for " + pin + ". " + resolved + " | After confirm: " + after);
    }

    public String deliveryBlock() {
        String block = between("Delivery details", "Seller");
        if (block.isBlank()) {
            block = between("Delivery", "Product highlights");
        }
        return Strings.clip(block, 500);
    }

    public String offerLines(String... needles) {
        List<String> lines = new ArrayList<>();
        for (String line : bodyText().split("\\R")) {
            String trimmed = line.trim();
            String lower = trimmed.toLowerCase();
            for (String needle : needles) {
                if (lower.contains(needle.toLowerCase()) && trimmed.length() < 160 && !lines.contains(trimmed)) {
                    lines.add(trimmed);
                    break;
                }
            }
            if (lines.size() == 8) {
                break;
            }
        }
        return String.join(" | ", lines);
    }

    public static final class PincodeResult {
        public final String pin;
        public final boolean suggestionSelected;
        public final String message;

        public PincodeResult(String pin, boolean suggestionSelected, String message) {
            this.pin = pin;
            this.suggestionSelected = suggestionSelected;
            this.message = message;
        }
    }

    private boolean applyClassicPincode(String pin) {
        for (WebElement input : driver.findElements(By.cssSelector("#pincode, input[name='pincode']"))) {
            if (!shown(input)) {
                continue;
            }
            safeClick(input);
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            input.sendKeys(pin);
            if (!clickLabel("Check", true)) {
                input.sendKeys(Keys.ENTER);
            }
            return true;
        }
        return false;
    }

    private WebElement pinBox() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(8)).until(d -> {
                for (WebElement el : d.findElements(By.cssSelector("input"))) {
                    String placeholder = el.getAttribute("placeholder");
                    if (shown(el) && placeholder != null && placeholder.toLowerCase().contains("pin")) {
                        return el;
                    }
                }
                return null;
            });
        } catch (TimeoutException e) {
            return null;
        }
    }

    private boolean mapPinFailed() {
        String block = deliveryBlock().toLowerCase();
        return block.contains("unable to pin") || block.contains("try again");
    }

    private boolean resolvedToPin(String block, String pin) {
        if (block == null || !pin.matches("\\d{6}")) {
            return false;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?<!\\d)(\\d{6})(?!\\d)").matcher(block);
        String found = "";
        while (matcher.find()) {
            found = matcher.group(1);
        }
        return pin.equals(found);
    }

    private WebElement addressSuggestion(String pin) {
        Object found = js.executeScript(FIND_ADDRESS, pin);
        if (found instanceof WebElement element && shown(element)) {
            return element;
        }
        return null;
    }

    private void clickAddressRow(WebElement suggestion) {
        js.executeScript(
                "const el = arguments[0];"
                        + "const rect = el.getBoundingClientRect();"
                        + "const x = rect.left + Math.min(40, rect.width / 2);"
                        + "const y = rect.top + rect.height / 2;"
                        + "let node = el;"
                        + "for (let i = 0; i < 4 && node; i++) {"
                        + "  for (const type of ['pointerdown','mousedown','pointerup','mouseup','click']) {"
                        + "    node.dispatchEvent(new MouseEvent(type, {bubbles:true, cancelable:true, view:window, clientX:x, clientY:y}));"
                        + "  }"
                        + "  if (typeof node.click === 'function') node.click();"
                        + "  node = node.parentElement;"
                        + "}",
                suggestion);
        try {
            new org.openqa.selenium.interactions.Actions(driver).moveToElement(suggestion).click().perform();
        } catch (RuntimeException ignored) {
            // The in-page click already ran.
        }
    }

    private WebElement smallestVisible(String label) {
        String needle = label.toLowerCase();
        String xpath = "//*[self::button or self::a or self::span or self::div][contains(translate(normalize-space(.),"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'" + needle + "')]";
        WebElement best = null;
        int bestLength = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath(xpath))) {
            if (!shown(el)) {
                continue;
            }
            String text;
            try {
                text = el.getText().replaceAll("\\s+", " ").trim();
            } catch (org.openqa.selenium.StaleElementReferenceException stale) {
                continue;
            }
            if (text.length() <= 40 && text.length() < bestLength) {
                best = el;
                bestLength = text.length();
            }
        }
        return best;
    }

    private void selectSizeIfPrompted() {
        String text = bodyText().toLowerCase();
        if (!text.contains("select size") && !text.contains("choose size") && !text.contains("size chart")) {
            return;
        }
        Object chosen = js.executeScript(
                "const labels = ['UK 9','UK 8','UK 7','UK 6','11','10','9','8','7','6'];"
                        + "const nodes = Array.from(document.querySelectorAll('button, div, span, li, a'));"
                        + "for (const label of labels) {"
                        + "  const hit = nodes.find(n => {"
                        + "    const t = (n.innerText || '').trim();"
                        + "    const r = n.getBoundingClientRect();"
                        + "    return t === label && r.width >= 16 && r.width <= 90 && r.height >= 16 && r.height <= 90;"
                        + "  });"
                        + "  if (hit) { hit.click(); return label; }"
                        + "}"
                        + "return '';");
        if (chosen != null && !chosen.toString().isBlank()) {
            Evidence.step("Selected offered size " + chosen);
        }
    }

    private static final String FIND_ADDRESS = """
            const pin = arguments[0];
            const nodes = Array.from(document.querySelectorAll('div, li, button, a'));
            let best = null;
            let bestLen = 1000;
            let specific = null;
            let specificLen = 1000;
            const boundary = new RegExp('(?:^|[^0-9])' + pin + '(?:[^0-9]|$)');
            for (const n of nodes) {
              const rect = n.getBoundingClientRect();
              if (rect.width < 80 || rect.height < 24 || rect.height > 140) continue;
              if (rect.bottom < 0 || rect.top > window.innerHeight || rect.right < 0) continue;
              const text = (n.innerText || '').replace(/\\s+/g, ' ').trim();
              if (!boundary.test(text) || text.length > 140 || text.length < pin.length + 8) continue;
              if (!/[A-Za-z]{3,}/.test(text) || !/india/i.test(text)) continue;
              if (/select delivery|location not set|exchange offer/i.test(text)) continue;
              const postal = text.toLowerCase().endsWith(pin + ' india');
              if (postal && text.length < specificLen) {
                specific = n;
                specificLen = text.length;
              } else if (!postal && text.startsWith(pin) && text.length < bestLen) {
                best = n;
                bestLen = text.length;
              }
            }
            return specific || best;
            """;

    private String purchaseArea() {
        String text = bodyText();
        int at = Strings.indexOfIgnoreCase(text, "Buy now");
        if (at < 0) {
            at = Strings.indexOfIgnoreCase(text, "Add to cart");
        }
        if (at < 0) {
            return Strings.clip(text, 240);
        }
        return text.substring(Math.max(0, at - 40), Math.min(text.length(), at + 180));
    }
}
