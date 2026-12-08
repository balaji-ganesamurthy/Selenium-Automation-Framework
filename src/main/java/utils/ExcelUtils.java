package utils;

import java.io.FileInputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtils implements AutoCloseable {

	private static final String EXCEL_FILE_PATH = "src/test/resources/testData/TestData.xlsx";

	private final XSSFWorkbook workbook;
	private final DataFormatter formatter = new DataFormatter();

	public ExcelUtils() {
		try (FileInputStream input = new FileInputStream(EXCEL_FILE_PATH)) {
			workbook = new XSSFWorkbook(input);
		} catch (IOException e) {
			throw new IllegalStateException("Could not open Excel test data file: " + EXCEL_FILE_PATH, e);
		}
	}

	public int getRowCount(String sheetName) {
		Sheet sheet = getSheet(sheetName);
		getHeaderRow(sheetName);

		int dataRowCount = 0;
		for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
			Row row = sheet.getRow(rowIndex);
			if (row != null && !isRowEmpty(row)) {
				dataRowCount++;
			}
		}
		return dataRowCount;
	}

	public int getLastRowIndex(String sheetName) {
		Sheet sheet = getSheet(sheetName);
		getHeaderRow(sheetName);
		return sheet.getLastRowNum();
	}

	public int getColumnCount(String sheetName) {
		Row headerRow = getHeaderRow(sheetName);
		return headerRow.getLastCellNum() < 0 ? 0 : headerRow.getLastCellNum();
	}

	public int getColumnIndex(String sheetName, String headerName) {
		if (headerName == null || headerName.trim().isEmpty()) {
			throw new IllegalArgumentException("Column header must not be null or blank.");
		}

		Row headerRow = getHeaderRow(sheetName);
		for (Cell cell : headerRow) {
			String actualHeader = formatter.formatCellValue(cell).trim();
			if (headerName.trim().equalsIgnoreCase(actualHeader)) {
				return cell.getColumnIndex();
			}
		}

		throw new IllegalArgumentException("Required column header '" + headerName + "' was not found in sheet '"
				+ sheetName + "'.");
	}

	public String getCellData(String sheetName, int rowNumber, int cellNumber) {
		if (rowNumber < 0 || cellNumber < 0) {
			throw new IllegalArgumentException("Row and column indexes must be zero or greater (row=" + rowNumber
					+ ", column=" + cellNumber + ").");
		}

		Row row = getSheet(sheetName).getRow(rowNumber);
		if (row == null) {
			return "";
		}

		Cell cell = row.getCell(cellNumber, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
		return cell == null ? "" : formatter.formatCellValue(cell);
	}

	private Sheet getSheet(String sheetName) {
		if (sheetName == null || sheetName.trim().isEmpty()) {
			throw new IllegalArgumentException("Sheet name must not be null or blank.");
		}

		Sheet sheet = workbook.getSheet(sheetName);
		if (sheet == null) {
			throw new IllegalArgumentException("Required sheet '" + sheetName + "' was not found in "
					+ EXCEL_FILE_PATH + ".");
		}
		return sheet;
	}

	private Row getHeaderRow(String sheetName) {
		Row headerRow = getSheet(sheetName).getRow(0);
		if (headerRow == null) {
			throw new IllegalStateException("Sheet '" + sheetName + "' does not contain a header row at index 0.");
		}
		return headerRow;
	}

	private boolean isRowEmpty(Row row) {
		for (Cell cell : row) {
			if (!formatter.formatCellValue(cell).trim().isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void close() {
		try {
			workbook.close();
		} catch (IOException e) {
			throw new IllegalStateException("Could not close Excel workbook: " + EXCEL_FILE_PATH, e);
		}
	}
}
