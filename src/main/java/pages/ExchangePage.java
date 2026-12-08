package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.Evidence;
import utilities.Strings;

import java.util.List;

public class ExchangePage extends BasePage {
    private static final List<String> BRANDS = List.of(
            "Samsung", "Apple", "Xiaomi", "Redmi", "OnePlus", "Realme", "vivo", "OPPO", "Nokia", "Motorola", "Google");

    public ExchangePage(WebDriver driver) {
        super(driver);
    }

    public String section() {
        String block = between("Exchange offer", "Bank offers");
        if (block.isBlank()) {
            block = between("Exchange", "Delivery");
        }
        return block;
    }

    public String selectOfferedDeviceWithoutConfirming() {
        String before = section();
        if (before.toLowerCase().contains("not available") || before.toLowerCase().contains("change pincode")) {
            return "Exchange selector was not offered. Nothing was confirmed. " + utilities.Strings.clip(before, 300);
        }
        String urlBefore = driver.getCurrentUrl();
        WebElement row = smallestExchangeRow();
        if (row != null) {
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", row);
            safeClick(row);
        }
        if (!driver.getCurrentUrl().equals(urlBefore) && driver.getCurrentUrl().toLowerCase().contains("checkout")) {
            driver.navigate().back();
            return "Exchange control left the product page toward checkout. Navigation was reversed. Nothing was confirmed. Section: "
                    + Strings.clip(before, 300);
        }
        String selectedBrand = "";
        for (String brand : BRANDS) {
            if (clickShortLabel(brand)) {
                selectedBrand = brand;
                Evidence.step("Selected offered brand: " + brand);
                break;
            }
        }
        String selectedModel = "";
        if (!selectedBrand.isBlank()) {
            selectedModel = clickFirstModel(selectedBrand);
            if (!selectedModel.isBlank()) {
                Evidence.step("Selected offered model: " + selectedModel);
            }
        }
        boolean confirmVisible = confirmVisible();
        if (confirmVisible) {
            Evidence.step("A confirm/apply control is visible and was not clicked.");
        }
        String after = section();
        return "Before: " + Strings.clip(before, 280)
                + " | Brand: " + (selectedBrand.isBlank() ? "not offered" : selectedBrand)
                + " | Model: " + (selectedModel.isBlank() ? "not offered" : selectedModel)
                + " | Confirm left unclicked: " + confirmVisible
                + " | After: " + Strings.clip(after, 280);
    }

    private WebElement smallestExchangeRow() {
        WebElement best = null;
        int bestLength = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath("//*[self::div or self::button or self::span or self::a]"))) {
            if (!shown(el)) {
                continue;
            }
            String text = el.getText().replaceAll("\\s+", " ").trim();
            String lower = text.toLowerCase();
            if (lower.contains("exchange") && text.length() < 80 && text.length() < bestLength) {
                best = el;
                bestLength = text.length();
            }
        }
        return best;
    }

    private boolean clickShortLabel(String label) {
        WebElement best = null;
        int bestLength = Integer.MAX_VALUE;
        for (WebElement el : driver.findElements(By.xpath("//*[self::div or self::button or self::li or self::span]"))) {
            if (!shown(el)) {
                continue;
            }
            String text = el.getText().replaceAll("\\s+", " ").trim();
            if (text.equalsIgnoreCase(label) && text.length() < bestLength) {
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

    private String clickFirstModel(String brand) {
        for (WebElement el : driver.findElements(By.xpath("//*[self::div or self::button or self::li or self::span]"))) {
            if (!shown(el)) {
                continue;
            }
            String text = el.getText().replaceAll("\\s+", " ").trim();
            String lower = text.toLowerCase();
            if (text.length() < 8 || text.length() > 60) {
                continue;
            }
            if (lower.contains("confirm") || lower.contains("apply") || lower.contains("continue") || lower.equalsIgnoreCase(brand)) {
                continue;
            }
            if (lower.contains("gb") || lower.matches(".*\\d.*")) {
                safeClick(el);
                return text;
            }
        }
        return "";
    }

    private boolean confirmVisible() {
        String text = bodyText().toLowerCase();
        return text.contains("confirm exchange") || text.contains("apply exchange");
    }
}
