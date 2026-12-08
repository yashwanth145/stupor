package utilities;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ExcelUtil {
    private ExcelUtil() {
    }

    public static Object[][] table(String sheetName, String... columns) {
        List<Map<String, String>> rows = read(sheetName);
        Object[][] data = new Object[rows.size()][columns.length];
        for (int i = 0; i < rows.size(); i++) {
            for (int c = 0; c < columns.length; c++) {
                data[i][c] = rows.get(i).getOrDefault(columns[c], "");
            }
        }
        return data;
    }

    public static List<Map<String, String>> read(String sheetName) {
        Path path = resolve();
        DataFormatter formatter = new DataFormatter();
        try (InputStream in = Files.newInputStream(path); Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalStateException("Sheet '" + sheetName + "' was not found in " + path);
            }
            Row header = sheet.getRow(0);
            if (header == null) {
                throw new IllegalStateException("Sheet '" + sheetName + "' has no header row");
            }
            List<String> headers = new ArrayList<>();
            for (int c = 0; c < header.getLastCellNum(); c++) {
                headers.add(formatter.formatCellValue(header.getCell(c)).trim());
            }
            List<Map<String, String>> rows = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                Map<String, String> values = new LinkedHashMap<>();
                boolean any = false;
                for (int c = 0; c < headers.size(); c++) {
                    String value = formatter.formatCellValue(row.getCell(c)).trim();
                    if (!value.isBlank()) {
                        any = true;
                    }
                    values.put(headers.get(c), value);
                }
                if (any || "NegativeSearch".equals(sheetName)) {
                    rows.add(values);
                }
            }
            return rows;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + path, e);
        }
    }

    private static Path resolve() {
        Path path = Path.of(ConfigReader.get("testdata.path", "src/test/resources/testdata.xlsx"));
        if (!path.isAbsolute()) {
            path = Path.of(System.getProperty("user.dir")).resolve(path);
        }
        if (!Files.exists(path)) {
            throw new IllegalStateException("Test data workbook not found: " + path);
        }
        return path;
    }
}
