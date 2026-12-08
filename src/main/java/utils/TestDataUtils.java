package utils;

import java.util.ArrayList;
import java.util.List;

public class TestDataUtils {

	public static Object[][] getLoginData() {
		String sheetName = "LoginData";
		String[] requiredHeaders = { "RunMode", "Username", "Password", "Product", "FirstName", "LastName",
				"ZipCode" };

		try (ExcelUtils excelUtils = new ExcelUtils()) {
			int lastRowIndex = excelUtils.getLastRowIndex(sheetName);
			int[] columns = new int[requiredHeaders.length];
			List<String> missingHeaders = new ArrayList<>();
			for (int i = 0; i < requiredHeaders.length; i++) {
				try {
					columns[i] = excelUtils.getColumnIndex(sheetName, requiredHeaders[i]);
				} catch (IllegalArgumentException e) {
					missingHeaders.add(requiredHeaders[i]);
				}
			}
			if (!missingHeaders.isEmpty()) {
				throw new IllegalStateException("Missing required column header(s) in sheet '" + sheetName + "': "
						+ String.join(", ", missingHeaders) + ". Add these headers to row 1.");
			}

			int runModeColumn = columns[0];
			int[] dataColumns = new int[requiredHeaders.length - 1];
			System.arraycopy(columns, 1, dataColumns, 0, dataColumns.length);

			int executableRows = 0;
			for (int row = 1; row <= lastRowIndex; row++) {
				if ("Y".equalsIgnoreCase(excelUtils.getCellData(sheetName, row, runModeColumn).trim())) {
					executableRows++;
				}
			}
			if (executableRows == 0) {
				throw new IllegalStateException("No executable test records found in sheet '" + sheetName
						+ "'. Mark at least one data row with RunMode='Y'.");
			}

			Object[][] data = new Object[executableRows][dataColumns.length];
			int dataIndex = 0;
			for (int row = 1; row <= lastRowIndex; row++) {
				if ("Y".equalsIgnoreCase(excelUtils.getCellData(sheetName, row, runModeColumn).trim())) {
					for (int column = 0; column < dataColumns.length; column++) {
						data[dataIndex][column] = excelUtils.getCellData(sheetName, row, dataColumns[column]);
					}
					dataIndex++;
				}
			}

			return data;
		}
	}
}
