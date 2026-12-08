package utilities;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PriceMath {
    private static final Pattern AMOUNT = Pattern.compile("₹\\s*([0-9]{1,3}(?:,[0-9]{2,3})+|[0-9]{3,7})|(?<!\\d)([0-9]{1,3}(?:,[0-9]{3}))(?!\\d)");
    private static final Pattern PERCENT = Pattern.compile("(?<!\\d)(\\d{1,2})\\s*%");

    private PriceMath() {
    }

    public record PriceDetails(Integer selling, Integer mrp, Integer percent, boolean consistent) {
        public static PriceDetails none() {
            return new PriceDetails(null, null, null, false);
        }

        public String summary() {
            return "selling=" + selling + ", mrp=" + mrp + ", shownPercent=" + percent
                    + ", calculatedPercent=" + (selling != null && mrp != null ? expectedPercent(mrp, selling) : "n/a")
                    + ", mathMatched=" + consistent;
        }
    }

    public static int expectedPercent(int mrp, int selling) {
        if (mrp <= 0) {
            return 0;
        }
        return (int) Math.round((mrp - selling) * 100.0 / mrp);
    }

    public static PriceDetails from(String text) {
        if (Strings.blank(text)) {
            return PriceDetails.none();
        }
        List<Integer> amounts = amounts(text);
        List<Integer> percents = percents(text);
        Integer bestSell = null;
        Integer bestMrp = null;
        Integer bestPercent = null;
        int bestDiff = Integer.MAX_VALUE;
        for (int percent : percents) {
            for (int low : amounts) {
                for (int high : amounts) {
                    if (high <= low) {
                        continue;
                    }
                    int diff = Math.abs(expectedPercent(high, low) - percent);
                    if (diff < bestDiff) {
                        bestDiff = diff;
                        bestSell = low;
                        bestMrp = high;
                        bestPercent = percent;
                    }
                }
            }
        }
        if (bestPercent != null && bestDiff <= 1) {
            return new PriceDetails(bestSell, bestMrp, bestPercent, true);
        }
        if (bestPercent != null && bestSell != null) {
            return new PriceDetails(bestSell, bestMrp, bestPercent, false);
        }
        Integer selling = amounts.isEmpty() ? null : amounts.get(0);
        return new PriceDetails(selling, null, percents.isEmpty() ? null : percents.get(0), false);
    }

    private static List<Integer> amounts(String text) {
        Set<Integer> values = new LinkedHashSet<>();
        Matcher matcher = AMOUNT.matcher(text);
        while (matcher.find()) {
            String raw = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            int start = matcher.start();
            int end = matcher.end();
            String window = text.substring(Math.max(0, start - 30), Math.min(text.length(), end + 30)).toLowerCase();
            if (window.contains("rating") || window.contains("review")) {
                continue;
            }
            int value = Integer.parseInt(raw.replace(",", ""));
            if (value >= 500) {
                values.add(value);
            }
        }
        return new ArrayList<>(values);
    }

    private static List<Integer> percents(String text) {
        List<Integer> values = new ArrayList<>();
        Matcher matcher = PERCENT.matcher(text);
        while (matcher.find()) {
            int value = Integer.parseInt(matcher.group(1));
            if (value > 0 && value < 90) {
                values.add(value);
            }
        }
        return values;
    }
}
