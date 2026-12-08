package utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    public static String capture(WebDriver driver, String name) {
        if (!(driver instanceof TakesScreenshot shot)) {
            return null;
        }
        try {
            Files.createDirectories(Path.of("screenshots"));
            String safe = (name == null ? "screen" : name).replaceAll("[^a-zA-Z0-9._-]", "_");
            Path target = Path.of("screenshots", safe + "_" + LocalDateTime.now().format(STAMP) + ".png");
            Path source = shot.getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target.toString();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
