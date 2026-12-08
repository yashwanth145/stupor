package listeners;

import base.BaseTest;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utilities.ConfigReader;
import utilities.Evidence;
import utilities.ScreenshotUtil;
import utilities.Strings;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class TestListener implements ITestListener, ISuiteListener {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Set<Integer> STARTED = ConcurrentHashMap.newKeySet();
    private static final Set<Integer> FINISHED = ConcurrentHashMap.newKeySet();
    private static final List<Row> ROWS = new ArrayList<>();
    private static final AtomicBoolean FLUSHED = new AtomicBoolean();
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();
    private static long suiteStart;

    @Override
    public void onStart(ISuite suite) {
        synchronized (TestListener.class) {
            if (extent != null) {
                return;
            }
            suiteStart = System.currentTimeMillis();
            try {
                Files.createDirectories(Path.of("reports"));
                Files.createDirectories(Path.of("screenshots"));
                Files.createDirectories(Path.of("logs"));
            } catch (Exception ignored) {
                // Directories are also created by BaseTest.
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/Flipkart-Automation-Report.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Flipkart Live Automation Report");
            spark.config().setReportName("Flipkart Selenium Execution");
            spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", ConfigReader.baseUrl());
            extent.setSystemInfo("Framework", "Selenium 4 + TestNG + Page Object Model");
            extent.setSystemInfo("Payment testing", "Out of scope");
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (!FLUSHED.compareAndSet(false, true) || extent == null) {
            return;
        }
        extent.setSystemInfo("Browser", BaseTest.browserInfo());
        extent.flush();
        writeSummary();
    }

    @Override
    public void onTestStart(ITestResult result) {
        if (!STARTED.add(System.identityHashCode(result)) || extent == null) {
            return;
        }
        String label = result.getMethod().getMethodName();
        if (result.getParameters() != null && result.getParameters().length > 0) {
            label = label + " " + Arrays.toString(result.getParameters());
        }
        ExtentTest test = extent.createTest(label, result.getMethod().getDescription());
        test.assignCategory(BaseTest.moduleFor(result.getTestClass().getRealClass().getSimpleName()));
        CURRENT.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        finish(result, "PASS", null);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        finish(result, "FAIL", result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        finish(result, "SKIP", result.getThrowable());
    }

    @Override
    public void onStart(ITestContext context) {
        // Suite listener owns report setup.
    }

    @Override
    public void onFinish(ITestContext context) {
        // Suite listener owns the flush so counts are written once.
    }

    private void finish(ITestResult result, String status, Throwable throwable) {
        if (!FINISHED.add(System.identityHashCode(result))) {
            return;
        }
        Evidence.Note note = Evidence.get();
        String id = Strings.blank(note.id) ? result.getMethod().getMethodName() : note.id;
        String module = Strings.blank(note.module)
                ? BaseTest.moduleFor(result.getTestClass().getRealClass().getSimpleName())
                : note.module;
        String expected = Strings.blank(note.expected) ? result.getMethod().getDescription() : note.expected;
        String actual = note.actual;
        if (Strings.blank(actual)) {
            actual = throwable == null ? "No actual result was recorded." : "See failure reason.";
        }
        String shot = screenshot(result);
        String when = STAMP.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(result.getStartMillis()), ZoneId.systemDefault()));
        String reason = reason(throwable);
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.assignCategory(module);
            test.info("Test Case ID: " + id);
            test.info("Testing Module: " + module);
            test.info("Expected Result: " + expected);
            test.info("Actual Result: " + actual);
            test.info("Execution Status: " + status);
            test.info("Execution Timestamp: " + when);
            for (String step : note.steps) {
                test.info(step);
            }
            String rel = relativeShot(shot);
            if ("PASS".equals(status)) {
                test.pass("Passed");
            } else if ("SKIP".equals(status)) {
                test.skip(reason.isBlank() ? "Skipped" : reason);
            } else if (rel != null && throwable != null) {
                test.fail(throwable, MediaEntityBuilder.createScreenCaptureFromPath(rel).build());
            } else if (rel != null) {
                test.fail(reason, MediaEntityBuilder.createScreenCaptureFromPath(rel).build());
            } else if (throwable != null) {
                test.fail(throwable);
            } else {
                test.fail(reason);
            }
            if (rel != null && !"FAIL".equals(status)) {
                try {
                    test.addScreenCaptureFromPath(rel, status);
                } catch (Exception ignored) {
                    test.info("Screenshot: " + shot);
                }
            }
            if (!reason.isBlank()) {
                test.info("Failure Reason: " + reason);
            }
        }
        synchronized (ROWS) {
            ROWS.add(new Row(id, result.getMethod().getMethodName(), module, expected, actual, status, when, reason, shot));
        }
        Evidence.reset();
        CURRENT.remove();
    }

    private String screenshot(ITestResult result) {
        Object existing = result.getAttribute("screenshot");
        if (existing != null) {
            return existing.toString();
        }
        boolean take = !"PASS".equals(statusOf(result)) || ConfigReader.screenshotOnPass();
        if (!take || BaseTest.currentDriver() == null) {
            return null;
        }
        String path = ScreenshotUtil.capture(BaseTest.currentDriver(), result.getMethod().getMethodName());
        if (path != null) {
            result.setAttribute("screenshot", path);
        }
        return path;
    }

    private static String statusOf(ITestResult result) {
        return switch (result.getStatus()) {
            case ITestResult.SUCCESS -> "PASS";
            case ITestResult.FAILURE -> "FAIL";
            case ITestResult.SKIP -> "SKIP";
            default -> "UNKNOWN";
        };
    }

    private static String relativeShot(String path) {
        if (path == null) {
            return null;
        }
        Path htmlDir = Path.of("reports").toAbsolutePath();
        Path shot = Path.of(path).toAbsolutePath();
        return htmlDir.relativize(shot).toString().replace(File.separatorChar, '/');
    }

    private static String reason(Throwable throwable) {
        if (throwable == null) {
            return "";
        }
        Throwable root = throwable;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String message = root.getMessage() == null ? "" : ": " + Strings.clip(root.getMessage(), 700);
        return root.getClass().getSimpleName() + message;
    }

    private static void writeSummary() {
        List<Row> rows;
        synchronized (ROWS) {
            rows = new ArrayList<>(ROWS);
        }
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        Map<String, int[]> modules = new LinkedHashMap<>();
        for (Row row : rows) {
            int[] counts = modules.computeIfAbsent(row.module, key -> new int[3]);
            if ("PASS".equals(row.status)) {
                passed++;
                counts[0]++;
            } else if ("FAIL".equals(row.status)) {
                failed++;
                counts[1]++;
            } else {
                skipped++;
                counts[2]++;
            }
        }
        int total = rows.size();
        double percent = total == 0 ? 0 : (passed * 100.0 / total);
        StringBuilder md = new StringBuilder();
        md.append("# Flipkart live execution summary\n\n");
        md.append("These figures come from this TestNG run against https://www.flipkart.com/. They are not hand-written.\n\n");
        md.append("- Browser: ").append(BaseTest.browserInfo()).append("\n");
        md.append("- Started: ").append(STAMP.format(LocalDateTime.ofInstant(Instant.ofEpochMilli(suiteStart), ZoneId.systemDefault()))).append("\n");
        md.append("- Finished: ").append(LocalDateTime.now().format(STAMP)).append("\n");
        md.append("- Total test cases: ").append(total).append("\n");
        md.append("- Passed: ").append(passed).append("\n");
        md.append("- Failed: ").append(failed).append("\n");
        md.append("- Skipped: ").append(skipped).append("\n");
        md.append(String.format("- Pass percentage (passed / total, skipped included): %.1f%%%n%n", percent));
        md.append("## Module-wise execution summary\n\n");
        md.append("| Module | Passed | Failed | Skipped |\n| --- | ---: | ---: | ---: |\n");
        for (Map.Entry<String, int[]> entry : modules.entrySet()) {
            int[] counts = entry.getValue();
            md.append("| ").append(entry.getKey()).append(" | ").append(counts[0]).append(" | ")
                    .append(counts[1]).append(" | ").append(counts[2]).append(" |\n");
        }
        md.append("\n## Test results\n\n");
        md.append("| ID | Test | Module | Status | Timestamp | Failure reason |\n| --- | --- | --- | --- | --- | --- |\n");
        for (Row row : rows) {
            md.append("| ").append(cell(row.id)).append(" | ").append(cell(row.name)).append(" | ")
                    .append(cell(row.module)).append(" | ").append(row.status).append(" | ")
                    .append(row.timestamp).append(" | ").append(cell(row.reason)).append(" |\n");
        }
        md.append("\n## Expected and actual\n\n");
        for (Row row : rows) {
            md.append("### ").append(row.id).append(" — ").append(row.status).append("\n\n");
            md.append("- Module: ").append(row.module).append("\n");
            md.append("- Expected: ").append(row.expected).append("\n");
            md.append("- Actual: ").append(row.actual).append("\n");
            if (!row.reason.isBlank()) {
                md.append("- Failure reason: ").append(row.reason).append("\n");
            }
            if (row.screenshot != null) {
                md.append("- Screenshot: `").append(row.screenshot).append("`\n");
            }
            md.append("\n");
        }
        try {
            Files.writeString(Path.of("reports", "execution-summary.md"), md.toString(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            // The Extent HTML report is still the primary artifact.
        }
    }

    private static String cell(String value) {
        return (value == null ? "" : value).replace("|", "/").replace("\n", " ");
    }

    private record Row(String id, String name, String module, String expected, String actual, String status,
                        String timestamp, String reason, String screenshot) {
    }
}
