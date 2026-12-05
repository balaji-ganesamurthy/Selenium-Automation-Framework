package utils;

public class TestDataUtils {
	
	public static Object[][] getLoginData() {
	    String sheetName = "LoginData";
	    int rowCount = ExcelUtils.getRowCount(sheetName);
	    int executableRows = 0;
	    int runModeColumn = ExcelUtils.getColumnIndex(sheetName, "RunMode");

	    for (int i = 1; i <= rowCount; i++) {
	        String runMode = ExcelUtils.getCellData(sheetName, i, runModeColumn);

	        if ("Y".equals(runMode)) {
	            executableRows++;
	        }
	    }

	    Object[][] data = new Object[executableRows][6];
	    String[] dataHeaders = {"Username", "Password", "Product", "FirstName", "LastName", "ZipCode"};
	    int[] dataColumns = new int[dataHeaders.length];
	    for (int i = 0; i < dataHeaders.length; i++) {
	        dataColumns[i] = ExcelUtils.getColumnIndex(sheetName, dataHeaders[i]);
	    }

	    int dataIndex = 0;

	    for (int i = 1; i <= rowCount; i++) {

	        String runMode = ExcelUtils.getCellData(sheetName, i, runModeColumn);

	        if ("Y".equals(runMode)) {
	            for (int column = 0; column < dataColumns.length; column++) {
	                data[dataIndex][column] = ExcelUtils.getCellData(sheetName, i, dataColumns[column]);
	            }

	            dataIndex++;
	        }
	    }

	    return data;
	}

}
