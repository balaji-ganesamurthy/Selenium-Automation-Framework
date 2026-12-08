package utils;

public class TestDataUtils {

	public static Object[][] getLoginData() {
		String sheetName = "LoginData";
		String[] dataHeaders = { "Username", "Password", "Product", "FirstName", "LastName", "ZipCode" };

		try (ExcelUtils excelUtils = new ExcelUtils()) {
			int lastRowIndex = excelUtils.getLastRowIndex(sheetName);
			int runModeColumn = excelUtils.getColumnIndex(sheetName, "RunMode");
			int[] dataColumns = new int[dataHeaders.length];
			for (int i = 0; i < dataHeaders.length; i++) {
				dataColumns[i] = excelUtils.getColumnIndex(sheetName, dataHeaders[i]);
			}

			int executableRows = 0;
			for (int row = 1; row <= lastRowIndex; row++) {
				if ("Y".equalsIgnoreCase(excelUtils.getCellData(sheetName, row, runModeColumn).trim())) {
					executableRows++;
				}
			}

			Object[][] data = new Object[executableRows][dataHeaders.length];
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
