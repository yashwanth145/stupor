package utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ProductSnapshot {
    private static final Set<String> BRANDS = Set.of(
            "samsung", "apple", "hp", "dell", "lenovo", "asus", "acer", "msi", "sony", "boat", "boult",
            "jbl", "noise", "oneplus", "xiaomi", "redmi", "realme", "vivo", "oppo", "motorola", "google", "infinix");
    private static final Pattern RATING = Pattern.compile("(?<!\\d)([1-5]\\.[0-9])\\s*(?:\\||ratings|rating)", Pattern.CASE_INSENSITIVE);
    private static final Pattern RAM = Pattern.compile("(\\d+\\s*GB)\\s*RAM", Pattern.CASE_INSENSITIVE);
    private static final Pattern STORAGE = Pattern.compile("(\\d+\\s*(?:GB|TB))\\s*(?:ROM|Storage|SSD|HDD)", Pattern.CASE_INSENSITIVE);
    private static final Pattern DISPLAY = Pattern.compile("(\\d+(?:\\.\\d+)?\\s*(?:cm|inch)[^\\n|]{0,40})", Pattern.CASE_INSENSITIVE);
    private static final Pattern CAMERA = Pattern.compile("(\\d+\\s*MP[^\\n|]{0,50})", Pattern.CASE_INSENSITIVE);
    private static final Pattern BATTERY = Pattern.compile("(\\d{3,5}\\s*mAh)", Pattern.CASE_INSENSITIVE);
    private static final Pattern PROCESSOR = Pattern.compile("(Helio[^\\n|]{0,40}|Snapdragon[^\\n|]{0,50}|Dimensity[^\\n|]{0,40}|Exynos[^\\n|]{0,30}|MediaTek[^\\n|]{0,40}|Intel[^\\n|]{0,40}|Ryzen[^\\n|]{0,30}|Apple\\s+[A-Z][0-9][^\\n|]{0,20})", Pattern.CASE_INSENSITIVE);

    public final String name;
    public final String url;
    public final String rawText;
    public final PriceMath.PriceDetails price;
    public final String rating;
    public final String brand;
    public final String ram;
    public final String storage;
    public final String display;
    public final String camera;
    public final String battery;
    public final String processor;

    private ProductSnapshot(String name, String url, String rawText) {
        this.name = name == null ? "" : name.trim();
        this.url = url == null ? "" : url;
        this.rawText = rawText == null ? "" : rawText;
        this.price = PriceMath.from(this.rawText);
        this.rating = first(RATING, this.rawText);
        this.ram = first(RAM, this.rawText);
        this.storage = first(STORAGE, this.rawText);
        this.display = first(DISPLAY, this.rawText);
        this.camera = first(CAMERA, this.rawText);
        this.battery = first(BATTERY, this.rawText);
        this.processor = first(PROCESSOR, this.rawText);
        this.brand = brandFrom(this.name);
    }

    public static ProductSnapshot parse(String name, String url, String rawText) {
        return new ProductSnapshot(name, url, rawText);
    }

    public List<String> differencesAgainst(ProductSnapshot other) {
        List<String> diffs = new ArrayList<>();
        compare(diffs, "Name", name, other.name);
        compare(diffs, "Brand", brand, other.brand);
        compare(diffs, "Price", money(price.selling()), money(other.price.selling()));
        compare(diffs, "MRP", money(price.mrp()), money(other.price.mrp()));
        compare(diffs, "Discount %", percent(price.percent()), percent(other.price.percent()));
        compare(diffs, "Rating", rating, other.rating);
        compare(diffs, "RAM", ram, other.ram);
        compare(diffs, "Storage", storage, other.storage);
        compare(diffs, "Processor", processor, other.processor);
        compare(diffs, "Display", display, other.display);
        compare(diffs, "Battery", battery, other.battery);
        compare(diffs, "Camera", camera, other.camera);
        return diffs;
    }

    public String field(String label) {
        return switch (label) {
            case "Name" -> shown(name);
            case "Brand" -> shown(brand);
            case "Price" -> money(price.selling());
            case "MRP" -> money(price.mrp());
            case "Discount %" -> percent(price.percent());
            case "Rating" -> shown(rating);
            case "RAM" -> shown(ram);
            case "Storage" -> shown(storage);
            case "Processor" -> shown(processor);
            case "Display" -> shown(display);
            case "Battery" -> shown(battery);
            case "Camera" -> shown(camera);
            default -> "Not shown";
        };
    }

    private static void compare(List<String> diffs, String field, String left, String right) {
        String a = shown(left);
        String b = shown(right);
        if (!a.equalsIgnoreCase(b)) {
            diffs.add(field + ": " + a + "  <>  " + b);
        }
    }

    private static String shown(String value) {
        return Strings.blank(value) ? "Not shown" : value.trim();
    }

    private static String money(Integer value) {
        return value == null ? "Not shown" : "₹" + String.format(Locale.US, "%,d", value);
    }

    private static String percent(Integer value) {
        return value == null ? "Not shown" : value + "%";
    }

    private static String first(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group(1).replaceAll("\\s+", " ").trim();
    }

    private static String brandFrom(String name) {
        if (Strings.blank(name)) {
            return "";
        }
        String[] parts = name.split("\\s+");
        if (parts.length == 0) {
            return "";
        }
        if (BRANDS.contains(parts[0].toLowerCase(Locale.ROOT))) {
            return parts[0];
        }
        if (parts.length > 1 && BRANDS.contains((parts[0] + " " + parts[1]).toLowerCase(Locale.ROOT))) {
            return parts[0] + " " + parts[1];
        }
        return parts[0];
    }
}
