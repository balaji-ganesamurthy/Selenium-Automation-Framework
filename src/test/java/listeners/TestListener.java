package listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

import base.BaseClass;
import utils.ExtentReportUtils;
import utils.ScreenshotUtils;

public class TestListener implements ITestListener {

	private static final Logger logger = LogManager.getLogger(TestListener.class);
	private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

	@Override
	public void onTestStart(ITestResult result) {
		logger.info("Test started: {}", result.getName());

		ExtentReports extent = ExtentReportUtils.getReport();
		if (extent == null) {
			logger.error("Extent report is not initialized; cannot create report entry for '{}'.", result.getName());
			return;
		}

		ExtentTest test = extent.createTest(getTestName(result));
		extentTest.set(test);
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		logger.info("Test passed: {}", result.getName());
		try {
			ExtentTest test = extentTest.get();
			if (test == null) {
				logger.warn("No Extent report entry exists for passed test '{}'.", result.getName());
			} else {
				test.pass("Test passed");
			}
		} finally {
			extentTest.remove();
		}
	}

	@Override
	public void onTestFailure(ITestResult result) {
		Throwable failure = result.getThrowable();
		logger.error("Test failed: " + result.getName(), failure);

		try {
			ExtentTest test = getOrCreateExtentTest(result);
			if (test != null) {
				if (failure == null) {
					test.fail("Test failed, but TestNG did not provide an exception.");
				} else {
					String message = failure.getMessage();
					test.fail(message == null || message.trim().isEmpty() ? failure.toString() : message);
				}
			}
		} catch (RuntimeException e) {
			logger.error("Could not record the failure details in Extent Reports for '" + result.getName() + "'.", e);
		}

		try {
			String screenshotPath = new ScreenshotUtils(BaseClass.getDriver()).takeScreenshot(result.getName());
			ExtentTest test = extentTest.get();
			if (test != null) {
				test.addScreenCaptureFromPath(screenshotPath);
			}
			logger.info("Failure screenshot saved to {}", screenshotPath);
		} catch (RuntimeException e) {
			logger.error("Could not capture or attach failure screenshot for '" + result.getName() + "'.", e);
		} finally {
			extentTest.remove();
		}
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		Throwable skipCause = result.getThrowable();
		String reason = skipCause == null ? "Test skipped."
				: "Test skipped: " + (skipCause.getMessage() == null ? skipCause.toString() : skipCause.getMessage());

		if (skipCause == null) {
			logger.info("Test skipped: {}", result.getName());
		} else {
			logger.warn("Test skipped: " + result.getName(), skipCause);
		}

		try {
			ExtentTest test = getOrCreateExtentTest(result);
			if (test != null) {
				test.skip(reason);
			}
		} catch (RuntimeException e) {
			logger.error("Could not record skipped test '" + result.getName() + "' in Extent Reports.", e);
		} finally {
			extentTest.remove();
		}
	}

	private ExtentTest getOrCreateExtentTest(ITestResult result) {
		ExtentTest test = extentTest.get();
		if (test != null) {
			return test;
		}

		ExtentReports extent = ExtentReportUtils.getReport();
		if (extent == null) {
			logger.error("Extent report is not initialized; cannot create report entry for '{}'.", result.getName());
			return null;
		}

		test = extent.createTest(getTestName(result));
		extentTest.set(test);
		return test;
	}

	private String getTestName(ITestResult result) {
		String testName = result.getName();
		Object[] parameters = result.getParameters();
		if (parameters != null && parameters.length > 0) {
			testName += " - " + parameters[0];
		}
		return testName;
	}
}
