package utilities;

public final class Strings {
    private Strings() {
    }

    public static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    public static String clip(String value, int max) {
        if (value == null) {
            return "";
        }
        String flat = value.replaceAll("[\\r\\n]+", " | ").replaceAll("\\s+", " ").trim();
        if (flat.length() <= max) {
            return flat;
        }
        return flat.substring(0, max) + "...";
    }

    public static int indexOfIgnoreCase(String text, String needle) {
        return indexOfIgnoreCase(text, needle, 0);
    }

    public static int indexOfIgnoreCase(String text, String needle, int from) {
        if (text == null || needle == null || from > text.length()) {
            return -1;
        }
        int start = Math.max(0, from);
        return text.toLowerCase().indexOf(needle.toLowerCase(), start);
    }
}
