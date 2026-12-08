package utilities;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public final class ComparisonReporter {
    private static final String[] FIELDS = {
            "Name", "Brand", "Price", "MRP", "Discount %", "Rating", "RAM", "Storage",
            "Processor", "Display", "Battery", "Camera"
    };

    private ComparisonReporter() {
    }

    public static String write(String testId, ProductSnapshot left, ProductSnapshot right, String nativeCompareText) {
        try {
            Files.createDirectories(Path.of("reports"));
            Path path = Path.of("reports", "comparison-" + testId + ".html");
            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\"><title>Comparison ")
                    .append(esc(testId))
                    .append("</title><style>body{font-family:Arial,sans-serif;margin:24px}table{border-collapse:collapse;width:100%}")
                    .append("td,th{border:1px solid #ccc;padding:8px;vertical-align:top}th{background:#f5f5f5}")
                    .append(".diff{background:#fff4e5}</style></head><body>");
            html.append("<h1>Flipkart product comparison ").append(esc(testId)).append("</h1>");
            html.append("<p>Generated ").append(esc(LocalDateTime.now().toString())).append(" from the live site.</p>");
            html.append("<table><tr><th>Attribute</th><th>Product A</th><th>Product B</th><th>Result</th></tr>");
            for (String field : FIELDS) {
                String a = left.field(field);
                String b = right.field(field);
                boolean different = !a.equalsIgnoreCase(b);
                html.append("<tr").append(different ? " class=\"diff\"" : "").append("><td>")
                        .append(esc(field)).append("</td><td>").append(esc(a)).append("</td><td>")
                        .append(esc(b)).append("</td><td>")
                        .append(different ? "Different" : "Same").append("</td></tr>");
            }
            html.append("</table>");
            html.append("<h2>Highlighted differences</h2><ul>");
            List<String> diffs = left.differencesAgainst(right);
            if (diffs.isEmpty()) {
                html.append("<li>No differing fields were parsed.</li>");
            } else {
                for (String diff : diffs) {
                    html.append("<li>").append(esc(diff)).append("</li>");
                }
            }
            html.append("</ul><h2>Flipkart compare page</h2><pre>");
            html.append(esc(Strings.blank(nativeCompareText)
                    ? "Flipkart compare was not available for this result set. The table above is built from the product pages."
                    : nativeCompareText));
            html.append("</pre><p><a href=\"").append(esc(left.url)).append("\">Product A</a><br><a href=\"")
                    .append(esc(right.url)).append("\">Product B</a></p></body></html>");
            Files.writeString(path, html.toString(), StandardCharsets.UTF_8);
            return path.toString();
        } catch (IOException e) {
            throw new IllegalStateException("Could not write comparison report", e);
        }
    }

    private static String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
